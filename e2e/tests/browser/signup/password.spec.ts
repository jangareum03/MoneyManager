import { test, expect } from '@playwright/test';
import {getSignupInput} from "../../helper/signup-locators";
import {
    expectElementCount,
    expectErrorMessage, expectSuccessMessage
} from "../../helper/signup-assertions";

const invalidPasswords = [
    '123456',
    '1234567',
    '123456789012345678901',
    '1234567890123456789012'
];

const validPasswords = [
    ['영문자 + 숫자', 'apple123'],
    ['영문자 + 특수문자', 'APPLE!!#'],
    ['영문자 + 숫자 + 특수문자', 'appLe12#']
];

const formatPasswords = [
    ['영어', 'abcdefgH'],
    ['숫자', '12345678'],
    ['특수문자', '!#%^*!#%^*'],
    ['숫자+특수문자', '12345#%^'],
    ['허용하지 않은 문자', '한글입력??@@']
];

test.beforeEach(async ({page}) => {
    await page.goto('/signup');
});


test.describe('비밀번호 입력란', () => {

    test.describe('최초 입력', () => {

        test('비밀번호를 입력하지 않고 포커스 아웃하면 필수 메시지가 표시된다.' , async ({ page }) => {
            const input = getSignupInput(page, '비밀번호');

            await input.focus();
            await input.blur();

            await expectErrorMessage(page, '비밀번호를 확인해주세요.');
        });

        for(const password of invalidPasswords) {
            test(`비밀번호를 ${password.length}자로 입력하면 길이 오류 메시지가 표시된다.`, async ({ page }) => {
                const input = getSignupInput(page, '비밀번호');

                await input.fill(password);
                await input.blur();

                await expectErrorMessage(page, '비밀번호는 8~20자로 입력해주세요.');
            });
        }

        for(const [type, password] of formatPasswords) {
            test(`비밀번호를 ${type}만 입력하면 형식 오류 메시지가 표시된다.`, async ({ page }) => {
                const input = getSignupInput(page, '비밀번호');

                await input.fill(password);
                await input.blur();

                await expectErrorMessage(page, '비밀번호는 영어, 숫자, 특수문자(!%#^*)만 조합하여 사용할 수 있습니다.');
            });
        }

        for(const [type, password] of validPasswords) {
            test(`비밀번호를 ${type} 조합으로 입력하면 메시지가 표시되지 않는다.`, async ({ page }) => {
                const input = getSignupInput(page, '비밀번호');

                await input.fill(password);
                await input.blur();

                await expect(
                    page.locator('.message')
                ).toHaveCount(0);
            });
        }

    });

    test.describe('비밀번호 변경', () => {

        test.beforeEach(async ({page}) => {
            const password = getSignupInput(page, '비밀번호');
            const rePassword = getSignupInput(page, '비밀번호 확인');

            await password.fill('test1234!!');
            await password.blur();

            await rePassword.fill('test1234!!');
            await rePassword.blur();

            await expect(
                page.locator('.signup__field:has(#re-password) .message--success')
            ).toHaveCount(1);
        })

        test('비밀번호가 일치하는 상태에서 비밀번호를 유효한 값으로 변경하면 변경된 값으로 재검증된다', async ({ page }) => {
            const password = getSignupInput(page, '비밀번호');

            //비밀번호 변경
            await password.fill('test1234');
            await password.blur();

            await expect(
                page.locator('.signup__field:has(#re-password) .message--error')
            ).toHaveCount(1);
        });

        test('비밀번호가 일치하는 상태에서 비밀번호를 유효하지 않은 값으로 변경하면 변경된 값으로 재검증된다', async ({ page }) => {
            const password = getSignupInput(page, '비밀번호');

            //비밀번호 변경
            await password.fill('test');
            await password.blur();

            await expect(
                page.locator('.signup__field:has(#password) .message--error')
            ).toHaveCount(1);

            await expect(
                page.locator('.signup__field:has(#re-password) .message')
            ).toHaveCount(0);
        });

    });

});


test.describe('비밀번호 확인 입력란', () => {

    test.describe('비밀번호 검증 실패 상태', () => {

        test.beforeEach(async ({page}) => {
            const password = getSignupInput(page, '비밀번호');

            await password.fill('test');
            await password.blur();
        });

        test('미입력 상태에서 포커스 아웃하면 필수 메시지가 표시된다.' , async ({ page }) => {
            const input = getSignupInput(page, '비밀번호 확인');

            await input.focus();
            await input.blur();

            await expect(
                page.locator('.signup__field:has(#password) .message--error')
            ).toHaveCount(1);

            await expect(
                page.locator('.signup__field:has(#re-password) .message')
            ).toHaveCount(0);
        });

        test('형식 불일치 상태에서 포커스 아웃하면 필수 메시지가 표시된다.' , async ({ page }) => {
            const input = getSignupInput(page, '비밀번호 확인');

            await input.fill('12345678');
            await input.blur();

            await expect(
                page.locator('.signup__field:has(#password) .message--error')
            ).toHaveCount(1);

            await expect(
                page.locator('.signup__field:has(#re-password) .message')
            ).toHaveCount(0);
        });

    });

    test.describe('비밀번호 검증 성공 상태', () => {

        test.beforeEach(async ({page}) => {
            const input = getSignupInput(page, '비밀번호');

            await input.fill('test1234');
            await input.blur();
        });

        test('비밀번호 확인를 입력하지 않고 포커스 아웃하면 불일치 오류 메시지가 표시된다.' , async ({ page }) => {
            const input = getSignupInput(page, '비밀번호 확인');

            await input.focus();
            await input.blur();

            await expectErrorMessage(page, '비밀번호가 일치하지 않습니다.');
        });

        for(const password of invalidPasswords) {
            test(`비밀번호를 ${password.length}자로 입력하면 불일치 오류 메시지가 표시된다.`, async ({ page }) => {
                const input = getSignupInput(page, '비밀번호 확인');

                await input.fill(password);
                await input.blur();

                await expectErrorMessage(page, '비밀번호가 일치하지 않습니다.');
            });
        }

        for(const [type, password] of formatPasswords) {
            test(`비밀번호를 ${type}만 입력하면 불일치 오류 메시지가 표시된다.`, async ({ page }) => {
                const input = getSignupInput(page, '비밀번호 확인');

                await input.fill(password);
                await input.blur();

                await expectErrorMessage(page, '비밀번호가 일치하지 않습니다.');
            });
        }

        test(`비밀번호와 동일하게 입력하면 성공 메시지가 표시된다.`, async ({ page }) => {
            const input = getSignupInput(page, '비밀번호 확인');

            await input.fill('test1234');
            await input.blur();

            await expectSuccessMessage(page, '비밀번호가 일치합니다.');
        });

    });

    test.describe('비밀번호 일치 성공 상태', () => {

        test.beforeEach(async ({page}) => {
            const password = getSignupInput(page, '비밀번호');
            const rePassword = getSignupInput(page, '비밀번호 확인');

            await password.fill('test1234!!');
            await password.blur();

            await rePassword.fill('test1234!!');
            await rePassword.blur();

            await expectElementCount(page, '.message-success', 1);
        });

        test('비밀번호 확인 값을 변경하면 오류 결과가 표시된다.,', async ({ page }) => {
            const input = getSignupInput(page, '비밀번호 확인');

            //첫번째 입력
            await input.fill('test');
            await input.blur();

            await expectErrorMessage(page, '비밀번호가 일치하지 않습니다.');
            await expectElementCount(page, '.message', 1);
        });

    });
    
});
