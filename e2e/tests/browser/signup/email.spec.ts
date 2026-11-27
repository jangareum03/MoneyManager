import { test  } from '@playwright/test';
import {getEmailSendButton, getSignupInput} from "../../helper/signup-locators";
import {
    expectElementCount,
    expectErrorMessage,
    expectTextNotExist
} from "../../helper/signup-assertions";

test.beforeEach(async ({page}) => {
    await page.goto('/signup');
});

test.describe('필수값 검증', () => {

    test('이메일을 입력하지 않고 전송 버튼을 클릭하면 오류 메시지가 표시된다.', async ({ page }) => {
        const email = getSignupInput(page, '이메일');

        await email.fill('');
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

    test('이미 가입된 이메일이면 오류 메시지가 표시된다.', async ({ page }) => {
        const email = getSignupInput(page, '이메일');

        await email.fill('test@test.com');
        await getEmailSendButton(page).click();

        await expectErrorMessage(page, '이미 사용 중인 이메일입니다.');
    });

    test('이메일 수정 후 전송버튼 클릭하면 기존 오류 메시지가 제거된다.', async ({ page }) => {
        const email = getSignupInput(page, '이메일');

        await email.fill('test');
        await getEmailSendButton(page).click();

        await expectErrorMessage(page, '이메일 형식에 맞게 입력해주세요.');

        await email.fill('test@example.com');

        await expectTextNotExist(page, '이메일 형식에 맞게 입력해주세요.');
        await expectElementCount(page, '.message', 0);
    });

});