import { test, expect } from '@playwright/test';
import {mockEmailDuplication, mockEmailSend} from "../../helper/signup-api-mocks";
import {getEmailSendButton, getSignupInput, getTimer} from "../../helper/signup-locators";
import {expectElementCount, expectErrorMessage, expectSuccessMessage} from "../../helper/signup-assertions";

test.describe('이메일 전송 성공', () => {

    test.beforeEach(async ({page}) => {
        await page.goto('/signup');

        await mockEmailDuplication(page);
        await mockEmailSend(page);
    })

    test('성공 메시지가 표시된다.', async ({page}) => {
        const email = getSignupInput(page, '이메일');

        await email.fill('test123@example.com');
        await getEmailSendButton(page).click();

        await expectSuccessMessage(page, '입력하신 이메일로 인증번호를 전송했습니다. 이메일을 확인해주세요.');
    });

    test('이메일 입력필드와 전송 버튼이 비활성화 된다.', async ({page}) => {
        const email = getSignupInput(page, '이메일');
        const button = getEmailSendButton(page);

        await email.fill('test123@example.com');
        await getEmailSendButton(page).click();

        await expect(email).toBeDisabled();
        await expect(button).toBeDisabled();
    })

    test('인증코드 입력필드가 표시된다.', async ({ page }) => {
        const email = getSignupInput(page, '이메일');
        const button = getEmailSendButton(page);

        await email.fill('test123@example.com');
        await button.click();

        const codeInput = page.getByPlaceholder('인증번호를 입력해주세요.');

        await expect(codeInput).toBeVisible();
        await expect(codeInput).toHaveClass('form-input');
    });

    test('타이머가 표시된다.', async ({page}) => {
        const email = getSignupInput(page, '이메일');
        const button = getEmailSendButton(page);

        await email.fill('test123@example.com');
        await button.click();

        const timer = getTimer(page);

        await expect(timer).toBeVisible();
        await expect(timer).toHaveClass('signup__timer');

        await expect(timer).toHaveText(/^\d{2}:\d{2}$/);
        await expect(timer).toHaveText('10:00');
        await expect(timer).toHaveText('09:59', {timeout: 1000});
    });

});


test.describe('이메일 전송 실패', () => {

    test.beforeEach(async ({page}) => {
        await page.goto('/signup');

        await mockEmailDuplication(page);
    });

    test('발송 불가한 이메일을 입력하면 실패 메시지가 표시된다.', async ({ page }) => {
        //given
        const message = '입력하신 이메일로 인증번호를 전송할 수 없습니다. 다른 이메일로 진행해주세요.';

        await mockEmailSend(page, {
            status : 422,
            code: 'API_REJECTED',
            message: message
        });

        //when
        const email = getSignupInput(page, '이메일');

        await email.fill('test123@example.com');
        await getEmailSendButton(page).click();

        //then
        await expectErrorMessage(page, message);
    });

    test('알럿 표시 후 이메일 입력필드에 포커스 된다.', async ({ page }) => {
        //given
        const message = '일시적인 오류가 발생했습니다. 잠시 후 다시 시도해주세요.';

        await mockEmailSend(page, {
            status : 500,
            code: 'API_ERROR',
            message: message
        });

        page.once('dialog', async dialog => {
            expect(dialog.message()).toBe(message);

            await dialog.accept();
        });

        //when
        const email = getSignupInput(page, '이메일');

        await email.fill('test123@example.com');
        await getEmailSendButton(page).click();

        //then
        await expect(email).toHaveClass(/form-input--error/);
        await expectElementCount(page, '.message', 0);
    });

});


test.describe('인증시간 관리', () => {

    test.beforeEach(async ({ page }) => {
        await page.clock.install();

        await page.goto('/signup');

        await mockEmailDuplication(page);
        await mockEmailSend(page);
    });

    test('시간이 만료되면 인증 만료 메시지가 표시된다.', async ({ page }) => {
        const email = getSignupInput(page, '이메일');

        await email.fill('test123@example.com');
        await getEmailSendButton(page).click();

        await expect(page.locator('#timer')).toHaveText('10:00');

        await page.clock.runFor(1000 * 60 * 10);

        await expect(page.getByText('인증시간이 만료되었습니다. 인증코드를 다시 요청해주세요.')).toBeVisible();
    });

    test('시간이 만료되면 인증번호 입력필드가 제거된다', async ({ page }) => {
        const email = getSignupInput(page, '이메일');

        await email.fill('test123@example.com');
        await getEmailSendButton(page).click();

        await expect(page.locator('#timer')).toHaveText('10:00');

        const code = page.locator('.signup__verification');

        await page.clock.runFor(10 * 60 * 1000);

        await expect(code).toHaveCount(0);
    });

    test('시간이 만료되면 타이머가 제거된다.', async ({ page }) => {
        const email = getSignupInput(page, '이메일');

        await email.fill('test123@example.com');
        await getEmailSendButton(page).click();

        await expect(page.locator('#timer')).toHaveText('10:00');

        const timer = getTimer(page);

        await page.clock.runFor(10 * 60 * 1000);

        await expect(timer).toHaveCount(0);
    });

    test('시간이 만료되면 이메일 입력필드와 버튼이 활성화가 된다.', async ({ page }) => {
        const email = getSignupInput(page, '이메일');
        const button = getEmailSendButton(page);

        await email.fill('test123@example.com');
        await button.click();

        await expect(page.locator('#timer')).toHaveText('10:00');

        await expect(email).toBeDisabled();
        await expect(button).toBeDisabled();

        await page.clock.runFor(10 * 60 * 1000);

        await expect(email).toBeEnabled();
        await expect(button).toBeEnabled();
    });

});


test.describe('이메일 발송 제한', () => {

    const message = '인증번호 발송 횟수를 초과했습니다. 5분 후 다시 시도해주세요.';

    test.beforeEach(async ({ page }) => {
        await page.clock.install();

        await page.goto('/signup');

        await mockEmailSend(page, {
            status : 422,
            code: 'LIMIT_EXCEEDED',
            message: message
        });
    })

    test('최대 횟수 초과에서 전송 버튼 클릭하면 이메일을 입력할 수 없다.', async ({ page }) => {
        const email = getSignupInput(page, '이메일');
        const button = getEmailSendButton(page);

        await email.fill('test123@example.com');
        await button.click();

        await expectErrorMessage(page, message);

        //이메일 입력필드 및 버튼 비활성화
        await expect(email).toBeDisabled();
        await expect(button).toBeDisabled();
    });

    test('5분이 지나면 이메일 입력 필드가 활성화 된다.', async ({ page }) => {
        const email = getSignupInput(page, '이메일');
        const button = getEmailSendButton(page);

        await email.fill('test123@example.com');
        await button.click();

        //비활성화
        await expect(email).toBeDisabled();
        await expect(button).toBeDisabled();

        await page.clock.runFor(1000 * 60 * 5);

        await expect(email).toBeEnabled();
        await expect(button).toBeEnabled();
    });

});