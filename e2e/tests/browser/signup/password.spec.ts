import { test, expect } from '@playwright/test';
import {getSignupInput} from "../../helper/signup-locators";
import {
    expectElementCount,
    expectErrorMessage,
    expectSuccessMessage,
    expectTextNotExist
} from "../../helper/signup-assertions";

test.beforeEach(async ({page}) => {
    await page.goto('/signup');
});


test.describe('필수값 검증', () => {

    test('비밀번호를 입력하지 않고 포커스 아웃하면 필수 메시지가 표시된다.', async ({ page }) => {
        const input = getSignupInput(page, '비밀번호');

        await input.focus();
        await input.blur();

        await expectErrorMessage(page, '비밀번호를 확인해주세요.');
    });

    test('비밀번호 확인을 입력하지 않고 포커스 아웃하면 필수 메시지가 표시된다.', async ({ page }) => {
        const input = getSignupInput(page, '비밀번호 확인');

        await input.focus();
        await input.blur();

        await expectErrorMessage(page, '비밀번호를 확인해주세요.');
    });

    test('비밀번호 입력 후 비밀번호 확인 입력하지 않고 포커스 아웃하면 필수 메시지가 표시된다.', async ({ page }) => {
        const password = getSignupInput(page, '비밀번호');

        await password.fill('test1234!!');
        await password.blur();

        const rePassword = getSignupInput(page, '비밀번호 확인');

        await rePassword.focus();
        await rePassword.blur();

        await expectErrorMessage(page, '비밀번호가 일치하지 않습니다.');
    });

});


test.describe('길이 검증', () => {

    const invalidPasswords = [
        '123456',
        '1234567',
        '123456789012345678901',
        '1234567890123456789012'
    ];

    for(const password of invalidPasswords) {
        test(`비밀번호를 ${password.length}자로 입력하면 오류 메시지가 표시된다.`, async ({ page }) => {
            const input = getSignupInput(page, '비밀번호');

            await input.fill(password);
            await input.blur();

            await expectErrorMessage(page, '비밀번호는 8~20자로 입력해주세요.');
        });
    }

})


test.describe('형식 검증', () => {

    const validPasswords = [
        ['영문자 + 숫자', 'apple123'],
        ['영문자 + 특수문자', 'APPLE!!#'],
        ['영문자 + 숫자 + 특수문자', 'appLe12#']
    ];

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

    const formatPasswords = [
        ['영어', 'abcdefgH'],
        ['숫자', '12345678'],
        ['특수문자', '!#%^*!#%^*'],
        ['숫자+특수문자', '12345#%^'],
        ['허용하지 않은 문자', '한글입력??@@']
    ];

    for(const [type, password] of formatPasswords) {
        test(`비밀번호를 ${type}만 입력하면 형식 오류 메시지가 표시된다.`, async ({ page }) => {
            const input = getSignupInput(page, '비밀번호');

            await input.fill(password);
            await input.blur();

            await expectErrorMessage(page, '비밀번호는 영어, 숫자, 특수문자(!%#^*)만 조합하여 사용할 수 있습니다.');
        });
    }

});


test.describe('비밀번호 일치 검사', () => {

    test('비밀번호와 비밀번호 확인을 일치하게 입력하면 성공 메시지가 표시된다.', async ({ page }) => {
        const password = getSignupInput(page, '비밀번호');
        const rePassword = getSignupInput(page, '비밀번호 확인');

        await password.fill('test1234!!');
        await rePassword.fill('test1234!!');

        await rePassword.blur();

        await expectSuccessMessage(page, '비밀번호가 일치합니다.');
        await expectElementCount(page, '.message', 1);
    });

    test('비밀번호와 비밀번호 확인이 일치하지 않게 입력하면 오류 메시지가 표시된다.', async ({ page }) => {
        const password = getSignupInput(page, '비밀번호');
        const rePassword = getSignupInput(page, '비밀번호 확인');

        await password.fill('test1234!!');
        await rePassword.fill('test');

        await rePassword.blur();

        await expectErrorMessage(page, '비밀번호가 일치하지 않습니다.');
        await expectElementCount(page, '.message', 1);
    });

    test('검증 후 비밀번호를 변경하면 최신 결과가 표시된다.,', async ({ page }) => {
        const password = getSignupInput(page, '비밀번호');

        //첫번째 입력
        await password.fill('test');
        await password.blur();

        await expectErrorMessage(page, '비밀번호는 8~20자로 입력해주세요.');

        //두번째 입력
        await password.fill('test123##');
        await expectTextNotExist(page, '비밀번호는 8~20자로 입력해주세요.');

        //세번째 입력
        await password.fill('12345###');
        await password.blur();

        await expectErrorMessage(page, '비밀번호는 영어, 숫자, 특수문자(!%#^*)만 조합하여 사용할 수 있습니다.');
    });

    test('형식 불일치한 비밀번호를 비밀번호 확인에 동일하게 입력하면 비밀번호 입력영역에 오류 메시지가 표시된다.', async ({ page }) => {
        const password = getSignupInput(page, '비밀번호');
        const rePassword = getSignupInput(page, '비밀번호 확인');

        //비밀번호 검사 실패
        await password.fill('test');
        await password.blur();

        //검사 실패한 비밀번호와 일치
        await rePassword.fill('test');
        await rePassword.blur();

        await expectElementCount(page, '.signup-page__input--error', 1);

        await expect(password).toHaveClass(/signup-page__input--error/);
        await expect(rePassword).not.toHaveClass(/signup-page__input--error/);
    });

});