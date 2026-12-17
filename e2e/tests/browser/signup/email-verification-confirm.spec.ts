import { test, expect } from '@playwright/test';
import {mockEmailConfirmation, mockEmailDuplication, mockEmailSend} from "../../helper/signup-api-mocks";
import {getEmailSendButton, getEmailVerificationButton, getSignupInput, getTimer} from "../../helper/signup-locators";
import {expectElementCount, expectErrorMessage, expectSuccessMessage} from "../../helper/signup-assertions";

test.beforeEach(async ({page}) => {
    await page.clock.install();

    await page.goto('/signup');

    await mockEmailDuplication(page);
    await mockEmailSend(page);

    const email = getSignupInput(page, '이메일');

    await email.fill('test123@example.com');
    await getEmailSendButton(page).click();
});


test.describe('입력값 검증', () => {

    test('인증번호 미입력하고 버튼을 클릭하면 오류 메시지가 표시된다.', async ({ page }) => {
        const input = getSignupInput(page, '인증번호');
        const button = getEmailVerificationButton(page);

        await input.fill('');
        await button.click();

        await expectErrorMessage(page, '인증코드를 확인해주세요.')
    });

});

test.describe('길이 검증', () => {

    const codes = [
        ['1자리', '1'],
        ['5자리', '12345'],
        ['7자리', '1234567']
    ];

    for(const [type, value] of codes) {
        test(`인증번호를 숫자 ${type} 입력하고 버튼을 클릭하면 오류 메시지가 표시된다.`, async ({ page }) => {
            const input = getSignupInput(page, '인증번호');
            const button = getEmailVerificationButton(page);

            await input.fill(value);
            await button.click();

            await expectErrorMessage(page, '인증코드는 6자리 숫자여야 합니다.');
        });
    }

});


test.describe('형식 검증', () => {

    const codes = [
        ['소문자 영어 + 숫자 조합', 'a1b2c3'],
        ['대문자 영어 + 숫자 조합', '124ABC'],
        ['특수문자 + 숫자 조합', '123$#6']
    ];

    for(const [type, value] of codes) {
        test(`인증번호를 ${type} 으로 입력하고 버튼을 클릭하면 오류 메시지가 표시된다.`, async ({ page }) => {
            const input = getSignupInput(page, '인증번호');
            const button = getEmailVerificationButton(page);

            await input.fill(value);
            await button.click();

            await expectErrorMessage(page, '인증코드는 6자리 숫자여야 합니다.');
        });
    }

});


test.describe('인증번호 일치 검사', () => {

    test('인증번호를 일치하게 입력하고 버튼을 클릭하면 성공 메시지가 표시된다.', async ({ page }) => {
        //인증번호 검증 api
        await mockEmailConfirmation(page);

        const input = getSignupInput(page, '인증번호');
        const button = getEmailVerificationButton(page);

        await input.fill('123456');
        await button.click();

        await expectSuccessMessage(page, '이메일 인증이 완료되었습니다.');

        await expectElementCount(page, '.form-input--error', 0);

        await expectElementCount(page, '.form-input--success', 1);
        await expectElementCount(page, '.message', 1);
    });

    test('인증번호를 일치하게 입력하고 버튼을 클릭하면 인증번호 입력필드와 타이머가 제거된다.', async ({ page }) => {
        //인증번호 검증 api
        await mockEmailConfirmation(page);

        await expectElementCount(page, '.signup__group', 8);

        const input = getSignupInput(page, '인증번호');
        const button = getEmailVerificationButton(page);

        await input.fill('123456');
        await button.click();

        await expectElementCount(page, '.signup__group', 7);
        await expectElementCount(page, '.signup__verification', 0);
    });

    test('인증번호를 일치하게 입력하고 버튼을 클릭하면 타이머가 제거된다.', async ({ page }) => {
        //인증번호 검증 api
        await mockEmailConfirmation(page);

        const input = getSignupInput(page, '인증번호');
        const button = getEmailVerificationButton(page);

        await input.fill('123456');
        await button.click();

        await expectElementCount(page, '#timer', 0);
    });

    test('인증번호를 불일치하게 입력하고 버튼을 클릭하면 실패 메시지가 표시된다.', async ({ page }) => {
        //인증번호 검증 api
        const message = '인증코드가 일치하지 않습니다. 다시 확인해주세요.';

        await mockEmailConfirmation(page, {
           status: 422, code: 'MISMATCH', message
        });

        const input = getSignupInput(page, '인증번호');
        const button = getEmailVerificationButton(page);

        await input.fill('123456');
        await button.click();

        await expectErrorMessage(page, message);
    });

    test('검증 후 인증번호를 변경하고 버튼을 클릭하면 최신 결과가 반영된다.', async ({ page }) => {
        await page.route('**/api/email-verifications/confirmations', async route => {
            const request = route.request();
            const body = request.postDataJSON();

            if(body.code === '112233') {
                await route.fulfill({
                    status: 422,
                    contentType: 'application/json',
                    body: JSON.stringify({
                        code: 'MISMATCH',
                        message: '인증코드가 일치하지 않습니다. 다시 확인해주세요.'
                    })
                });

                return;
            }

            if(body.code === '123456') {
                await route.fulfill({
                    status: 200,
                    contentType: 'application/json',
                    body: JSON.stringify({
                        code: '',
                        message: '이메일 인증이 완료되었습니다.'
                    })
                });
            }
        });

        const input = getSignupInput(page, '인증번호');
        const button = getEmailVerificationButton(page);

        //첫번째 시도 실패
        await input.fill('112233');
        await button.click();

        await expectErrorMessage(page, '인증코드가 일치하지 않습니다. 다시 확인해주세요.');

        //두번째 시도 성공
        await input.fill('123456');
        await button.click();

        await expectSuccessMessage(page, '이메일 인증이 완료되었습니다.');

        await expectElementCount(page, '.message', 1);
        await expectElementCount(page, '.form-input--success', 1);

        await expectElementCount(page, '.form-input--error', 0);
    });

});


test.describe('인증시간 검사', () => {

    test.beforeEach(async ({ page }) => {
        await page.route('**/api/email-verifications/confirmations', async route => {
            const request = route.request();
            const body = request.postDataJSON();

            if(body.code === '111111') {
                await route.fulfill({
                    status: 422,
                    contentType: 'application/json',
                    body: JSON.stringify({
                        code: 'DATA_EXPIRED',
                        message: '인증코드가 일치하지 않습니다. 다시 확인해주세요.'
                    })
                });

                return;
            }

            if(body.code === '123456') {
                await route.fulfill({
                    status: 200,
                    contentType: 'application/json',
                    body: JSON.stringify({
                        code: '',
                        message: '이메일 인증이 완료되었습니다.'
                    })
                });
            }
        });
    });

    test('인증시간 만료 5초 전에는 인증이 가능하다.', async ({ page }) => {
        const input = getSignupInput(page, '인증번호');
        const button = getEmailVerificationButton(page);

        const timer = getTimer(page);
        await expect(timer).toHaveText('10:00');

        //9분 55초 지남
        await page.clock.runFor((1000 * 60 * 9) + (1000 * 55));

        await input.fill('123456');
        await button.click();

        await expectSuccessMessage(page, '이메일 인증이 완료되었습니다.');
    });

    test('인증시간 만료 2초 전에는 인증이 가능하다.', async ({ page }) => {
        const input = getSignupInput(page, '인증번호');
        const button = getEmailVerificationButton(page);

        await input.fill('123456');

        const timer = getTimer(page);
        await expect(timer).toHaveText('10:00');

        // 9분 58초 경과,
        await page.clock.runFor((1000 * 60 * 9) + (1000 * 58));
        await expect(timer).toHaveText('00:02');

        await button.click();

        await expectSuccessMessage(page, '이메일 인증이 완료되었습니다.');
    });

    test('인증시간 만료되는 정각에는 인증이 불가능하다.', async ({ page }) => {
        const input = getSignupInput(page, '인증번호');

        await input.fill('111111');

        const timer = getTimer(page);
        await expect(timer).toHaveText('10:00');

        //10분 지남
        await page.clock.runFor((1000 * 60 * 10));

        await expectErrorMessage(page, '인증시간이 만료되었습니다. 인증코드를 다시 요청해주세요.');
    });

});


test.describe('인증번호 만료', () => {

    test('인증번호를 만료된 번호로 입력하고 버튼을 클릭하면 실패 메시지가 표시된다.', async ({ page }) => {
        //인증번호 검증 api
        const message = '인증시간이 만료되었습니다. 인증코드를 다시 요청해주세요.';

        await mockEmailConfirmation(page, {
            status: 422, code: 'DATA_EXPIRED', message
        });

        const input = getSignupInput(page, '인증번호');
        const button = getEmailVerificationButton(page);

        await input.fill('123456');
        await button.click();

        await expectErrorMessage(page, message);
    });

    test('인증번호를 만료된 번호로 입력하고 버튼을 클릭하면 인증번호 입력필드가 제거된다.', async ({ page }) => {
        //인증번호 검증 api
        const message = '인증시간이 만료되었습니다. 인증코드를 다시 요청해주세요.';

        await mockEmailConfirmation(page, {
            status: 422, code: 'DATA_EXPIRED', message
        });

        const input = getSignupInput(page, '인증번호');
        const button = getEmailVerificationButton(page);

        await input.fill('123456');
        await button.click();

        await expectElementCount(page, '.signup__verification', 0);
    });

    test('인증번호를 만료된 번호로 입력하고 버튼을 클릭하면 이메일 입력필드와 전송버튼이 활성화된다.', async ({ page }) => {
        //인증번호 검증 api
        const message = '인증시간이 만료되었습니다. 인증코드를 다시 요청해주세요.';

        await mockEmailConfirmation(page, {
            status: 422, code: 'DATA_EXPIRED', message
        });

        const input = getSignupInput(page, '인증번호');
        const button = getEmailVerificationButton(page);

        await input.fill('123456');
        await button.click();

        await expect(getSignupInput(page,'이메일')).toBeEnabled();
        await expect(getEmailSendButton(page)).toBeEnabled();
    });

});


test.describe('인증번호 재발급', async () => {

    test('재발급 성공하면 타이머가 초기화된다.', async ({ page }) => {
        //최초 발급
        const timer = getTimer(page);

        await expect(timer).toHaveText('10:00');

        //1분 경과
        await page.clock.runFor(1000 * 60);

        await expect(timer).toHaveText('09:00');

        await page.clock.runFor(1000 * 60 * 10);
        await expectErrorMessage(page, '인증시간이 만료되었습니다. 인증코드를 다시 요청해주세요.');

        //재발급
        await getEmailSendButton(page).click();

        await expect(timer).toHaveText('10:00');
    });

});