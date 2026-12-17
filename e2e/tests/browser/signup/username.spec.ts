import { test, expect } from '@playwright/test';
import {getDuplicationButton, getSignupInput} from "../../helper/signup-locators";
import {expectErrorMessage, expectSuccessMessage, expectTextNotExist} from "../../helper/signup-assertions";

test.beforeEach(async ({page}) => {
    await page.goto('/signup');
});


test.describe('입력값 검증', () => {

    test('아이디를 입력하지 않고 중복확인 버튼을 클릭하면 필수 메시지가 표시된다.', async ({ page }) => {
        const input = getSignupInput(page, '아이디');
        const button = getDuplicationButton(page);

        await input.focus();
        await button.click();

        await expectErrorMessage(page, '아이디를 확인해주세요.');
    });

});


test.describe('중복확인 결과', () => {

    test('중복된 아이디를 입력하면 중복 메시지가 표시된다.', async ({ page }) => {
        const input = getSignupInput(page, '아이디');
        const button = getDuplicationButton(page);

        await input.fill('test123');
        await button.click();

        await expectErrorMessage(page, '이미 사용 중인 아이디입니다.');
    });

    test('사용 가능한 아이디를 입력하면 성공 메시지가 표시된다.', async ({page}) => {
        const input = getSignupInput(page, '아이디');
        const button = getDuplicationButton(page);

        await input.fill('hong123');
        await button.click();

        await expectSuccessMessage(page, '사용 가능한 아이디입니다.');
    });

});


test.describe('값 변경', () => {

    test('검증 후 값을 변경하면 기존 메시지는 제거된다.', async ({ page }) => {
        const input = getSignupInput(page, '아이디');
        const button = getDuplicationButton(page);

        const message = '아이디는 4~15자로 입력해주세요.';

        //첫번째 입력값: 아이디 형식 불일치
        await input.fill('hon');
        await button.click();

        await expectErrorMessage(page, message);

        await input.fill('hong123');

        await expectTextNotExist(page, message);
    })

    test('검증값을 변경 후 중복확인 버튼을 클릭하면 기존 메시지는 제거된다.', async ({ page }) => {
        const input = getSignupInput(page, '아이디');
        const button = getDuplicationButton(page);

        //첫번째 입력값: 사용 가능한 아이디
        await input.fill('hong123');
        await button.click();

        await expectSuccessMessage(page, '사용 가능한 아이디입니다.');

        //두번째 입력값: 사용 불가능한 아이디
        await input.fill('test123');
        await button.click();

        await expectErrorMessage(page, '이미 사용 중인 아이디입니다.');
        await expectTextNotExist(page, '사용 가능한 아이디입니다.');
    });

});


test.describe('비동기 처리', () => {

    test('기존 입력값과 동일하면 아무것도 하지 않는다.', async ({ page }) => {
        let requestCount = 0;

        page.on('request', request => {
            if(request.url().includes('/api/accounts/username-availability')) {
                requestCount++;
            }
        });

        const responsePromise = page.waitForResponse(response =>
            response.url().includes('/api/accounts/username-availability')
        );

        const input = getSignupInput(page, '아이디');
        const button = getDuplicationButton(page);

        await input.fill('hong123');
        await button.click();

        await responsePromise;

        await button.click();

        expect(requestCount).toBe(1);

        await input.focus();

        await expect(page.locator('.message')).toHaveCount(1);
    });

    test('오래된 요청보다 최신 요청의 결과를 우선 표시한다.', async ({ page }) => {
        const input = getSignupInput(page, '아이디');
        const button = getDuplicationButton(page);

        const successMessage = '사용 가능한 아이디입니다.';
        const failMessage = '이미 사용 중인 아이디입니다.';

        await page.route('**/api/accounts/username-availability**', async route => {
            const url = new URL(route.request().url());
            const username = url.searchParams.get('username');

            if(username === 'hong123') {
                await new Promise(resolve => setTimeout(resolve, 2000));
            }

            await route.fulfill({
                status: 200,
                contentType: 'application/json',
                body: JSON.stringify({
                    success: true,
                    message: username === 'hong123'
                        ? successMessage
                        : failMessage,
                    data: {
                        available: username === 'hong123'
                    }
                })
            });
        });

        //첫번째 요청
        await input.fill('hong123');
        await button.click();

        //두번째 요청
        await input.fill('test123');
        await button.click();

        await expectErrorMessage(page, failMessage);

        await page.waitForTimeout(2500);

        await expectTextNotExist(page, successMessage);
        await expectErrorMessage(page, failMessage);
    });

});


test.describe('예외 처리', () => {

    test('아이디 중복 확인 중 네트워크 오류가 발생하면 알럿을 표시한다.', async ({ page }) => {
        await page.route('**/api/accounts/username-availability**', async route => {
            return route.abort('failed');
        });

        const input = getSignupInput(page, '아이디');
        const button = getDuplicationButton(page);

        await input.fill('hong123');
        await button.click();

        const dialog = await page.waitForEvent('dialog');

        expect(dialog.type()).toBe('alert');
        expect(dialog.message()).toBe('일시적인 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');

        await dialog.accept();
    });

});