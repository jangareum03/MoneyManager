import {expect, test} from '@playwright/test';
import {
    getDuplicationButton,
    getEmailSendButton,
    getEmailVerificationButton,
    getSignupInput,
    getSubmitButton
} from "../../helper/signup-locators";
import {expectElementCount, expectErrorMessage} from "../../helper/signup-assertions";
import {checkName, checkPassword, checkUsernameDuplication} from "../../helper/auth";
import {mockEmailConfirmation, mockEmailDuplication, mockEmailSend} from "../../helper/signup-api-mocks";

test.beforeEach(async ({page}) => {
    await page.goto('/signup');
});

test.describe('회원가입 필수항목 검증' , () => {

    test.describe('아이디 중복 확인', () => {

        test('아이디 중복 확인 미진행 상태에서 회원가입을 시도하면 실패한다', async ({ page }) => {
            await getSubmitButton(page).click();

            await expectErrorMessage(
                getSignupInput(page, '아이디').locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]'),
                '아이디를 확인해주세요.'
            );
        });

        test('아이디 중복 확인 실패 상태에서 회원가입을 시도하면 실패한다.', async ({ page }) => {
            const input = getSignupInput(page, '아이디');

            await input.fill('test');
            await getDuplicationButton(page).click();

            await getSubmitButton(page).click();

            const parent = getSignupInput(page, '아이디').locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]');

            await expectElementCount(parent, '.message', 1);
            await expectErrorMessage(parent, '아이디를 확인해주세요.');
        });

    });

    test.describe('비밀번호 확인', () => {

        test.beforeEach(async ({page}) => {
            await checkUsernameDuplication(page, 'hong123');
        })

        test('비밀번호 미입력 상태에서 회원가입을 시도하면 실패한다', async ({ page }) => {
            await getSubmitButton(page).click();

            await expectErrorMessage(
                getSignupInput(page, '비밀번호').locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]'),
                '비밀번호를 확인해주세요.'
            );
        });

        test('비밀번호 확인 미입력 상태에서 회원가입을 시도하면 실패한다', async ({ page }) => {
            const password = getSignupInput(page, '비밀번호');

            //비밀번호 입력 완료
            await password.fill('password123');
            await password.blur();

            await getSubmitButton(page).click();

            await expectErrorMessage(
                password.locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]'),
                '비밀번호를 확인해주세요.'
            );
        });

        test('비밀번호 일치 실패 상태에서 회원가입을 시도하면 실패한다.', async ({ page }) => {
            const password = getSignupInput(page, '비밀번호');
            const confirm = getSignupInput(page, '비밀번호 확인');

            //비밀번호 입력 완료
            await password.fill('password123');
            await password.blur();

            //비밀번호 확인 입력 완료
            await confirm.fill('password');
            await confirm.blur();

            await getSubmitButton(page).click();

            const parent = password.locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]');

            await expectElementCount(parent, '.message', 1);
            await expectErrorMessage(parent, '비밀번호를 확인해주세요.');
        });

    });

    test.describe('이름 확인', () => {

        test.beforeEach(async ({page}) => {
            await checkUsernameDuplication(page, 'hong123');
            await checkPassword(page, 'password123');
        });

        test('이름 검증 미진행 상태에서 회원가입을 시도하면 실패한다.', async ({ page }) => {
            await getSubmitButton(page).click();

            await expectErrorMessage(
                getSignupInput(page, '이름').locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]'),
                '이름을 확인해주세요.'
            );
        });

        test('이름 검증 실패 상태에서 회원가입을 시도하면 실패한다.', async ({ page }) => {
            const name = getSignupInput(page, '이름');

            await name.fill('홍');
            await name.blur();

            const parent = name.locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]');

            await expectErrorMessage(
                parent,
                '이름을 확인해주세요.'
            );
            await expectElementCount(parent, '.message', 1);
        });

    });

    test.describe('이메일 확인', () => {

        test.beforeEach(async ({page}) => {
            await checkUsernameDuplication(page, 'hong123');
            await checkPassword(page, 'test1234');
            await checkName(page, '홍길동');
        });

        test('이메일 인증 확인 미진행 상태에서 회원가입을 시도하면 실패한다', async ({ page }) => {
            await getSubmitButton(page).click();

            await expectErrorMessage(
                getSignupInput(page, '이메일').locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]'),
                '이메일을 확인해주세요.'
            );
        });

        test('이메일 검사 실패 상태에서 회원가입을 시도하면 실패한다.', async ({ page }) => {
            const email = getSignupInput(page, '이메일');

            await email.fill('test');
            await getEmailSendButton(page).click();

            await getSubmitButton(page).click();

            const parent = email.locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]');

            await expectElementCount(parent, '.message', 1);
            await expectErrorMessage(parent, '이메일을 확인해주세요.');
        });

        test('이메일 인증 실패 상태에서 회원가입을 시도하면 실패한다.', async ({ page }) => {
            await mockEmailDuplication(page);
            await mockEmailSend(page);

            const email = getSignupInput(page, '이메일');

            await email.fill('test@example.com');
            await getEmailSendButton(page).click();

            const code = getSignupInput(page, '인증번호');

            await code.fill('12');
            await getEmailVerificationButton(page).click();

            await getSubmitButton(page).click();

            const parent = email.locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]');

            await expectElementCount(parent, '.message', 1);
            await expectErrorMessage(parent, '이메일을 확인해주세요.');
        });

    });

});