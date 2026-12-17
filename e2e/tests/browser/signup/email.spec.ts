import {expect, test} from '@playwright/test';
import { getEmailSendButton, getSignupInput } from "../../helper/signup-locators";
import {
    expectElementCount,
    expectErrorMessage,
    expectTextNotExist
} from "../../helper/signup-assertions";

test.beforeEach(async ({page}) => {
    await page.goto('/signup');
});

test.describe('최초 입력', () => {

    test('이메일을 입력하지 않고 전송 버튼을 클릭하면 오류 메시지가 표시된다.', async ({ page }) => {
        const email = getSignupInput(page, '이메일');

        await email.focus();
        await getEmailSendButton(page).click();

        await expectErrorMessage(page, '이메일을 확인해주세요.');
    });

});


test.describe('형식 검증', () => {

    const emailFormats = [
        ["전체에 특수문자 2개 입력", "apple12@exa@mple.com"],
        ["전체에 마핌표가 미입력", "test@examplecom"],
        ["로컬파트에 한글을 입력", "한글@example.com"],
        ["로컬파트에 !를 입력", "apple!12@example.com"],
        ["도메인파트에 한글을 입력", "test@example가.comㄱ"],
        ["도메인파트 끝이 마침표로 입력", "test@example.com."]
    ];

    for(const [format, value] of emailFormats) {
        test(`이메일 ${format}하고 전송 버튼을 클릭하면 오류 메시지가 표시된다.`, async ({ page }) => {
            const email = getSignupInput(page, '이메일');

            await email.fill(value);
            await getEmailSendButton(page).click();

            await expectErrorMessage(page, '이메일 형식에 맞게 입력해주세요.');
        });
    }

});


test.describe('중복확인 결과', () => {

    test('이미 가입된 이메일이면 중복 메시지가 표시된다.', async ({ page }) => {
        const email = getSignupInput(page, '이메일');

        await email.fill('test@test.com');
        await getEmailSendButton(page).click();

        await expectErrorMessage(page, '이미 사용 중인 이메일입니다.');
    });

    test('사용 가능한 이메일을 입력하면 전송 성공 메시지가 표시된다.', async ({ page }) => {
        const input = getSignupInput(page, '이메일');

        await input.fill('hong123@test.com');
        await getEmailSendButton(page).click();

        await expectElementCount(page, '.message--success', 1);
    });

});


test.describe('비동기 처리', () => {

    test('기존 입력값과 동일해도 중복을 확인한다.', async ({ page }) => {
        let requestCount = 0;

        page.on('request', request => {
            if(request.url().includes('/api/accounts/email-availability')) {
                requestCount++;
            }
        });

        const input = getSignupInput(page, '이메일');
        const button = getEmailSendButton(page);

        await input.fill('hong123@example.com');

        const firstResponse = page.waitForResponse(response =>
            response.url().includes('/api/accounts/email-availability')
        );

        await button.click();
        await firstResponse;

        expect(requestCount).toBe(1);

        const secondResponse = page.waitForResponse(response =>
            response.url().includes('/api/accounts/email-availability')
        );

        await button.click();
        await secondResponse;

        expect(requestCount).toBe(2);
    });

    test('오래된 요청보다 최신 요청의 결과를 우선 표시한다.', async ({ page }) => {
        const input = getSignupInput(page, '이메일');
        const button = getEmailSendButton(page);

        const firstMessage = '이미 사용 중인 이메일입니다.';
        const secondMessage = '이메일 형식에 맞게 입력해주세요.';

        await page.route('**/api/accounts/email-availability**', async route => {
            const url = new URL(route.request().url());
            const email = url.searchParams.get('email');

            if(email === 'hong123@example.com') {
                await new Promise(resolve => setTimeout(resolve, 2000));
            }

            await route.fulfill({
                status: 200,
                contentType: 'application/json',
                body: JSON.stringify({
                    success: true,
                    message: email === 'hong123@example.com'
                        ? firstMessage
                        : secondMessage,
                    data: {
                        available: false
                    }
                })
            });
        });

        //첫번째 요청
        await input.fill('hong123@example.com');
        await button.click();

        //두번째 요청
        await input.fill('test123');
        await button.click();

        await expectErrorMessage(page, secondMessage);

        await page.waitForTimeout(2500);

        await expectTextNotExist(page, firstMessage);
        await expectErrorMessage(page, secondMessage);
    });

});