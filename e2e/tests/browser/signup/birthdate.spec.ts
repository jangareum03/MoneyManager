import { test} from '@playwright/test';
import {getSignupInput} from "../../helper/signup-locators";
import {expectElementCount, expectErrorMessage} from "../../helper/signup-assertions";

const invalidLengths = [
    '123456',
    '1234567',
    '123456789',
    '1234567890'
];

const invalidFormats = [
    ['영문자', 'abcdefgh'],
    ['한글', '구공공구일이일이'],
    ['한자', '2000年1月1'],
    ['한자 + 숫자', '20001月1日']
];

test.beforeEach(async ({page}) => {
    await page.goto('/signup');
});

test.describe('생년월일 입력필드', () => {

    test.describe('최초 입력',  () => {

        test('이름을 입력하지 않고 포커스 아웃하면 오류 메시지가 미표시된다.', async ({page}) => {
            const input = getSignupInput(page, '생년월일');

            await input.focus();
            await input.blur();

            await expectElementCount(input.locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]'), '.message', 0);
        });

        for(const birthdate of invalidLengths) {
            test(`생년월일을 ${birthdate.length}자로 입력하면 형식 오류 메시지가 표시된다.`, async ({page}) => {
                const input = getSignupInput(page, '생년월일');

                await input.fill(birthdate);
                await input.blur();

                await expectErrorMessage(
                    input.locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]'),
                    '생년월일은 숫자로 YYYYMMDD 형식으로 입력해주세요.'
                );
            });
        }

        for(const [type, birthdate] of invalidFormats) {
            test(`생년월일을 ${type}로 입력하면 형식 오류 메시지가 표시된다.`, async ({page}) => {
                const input = getSignupInput(page, '생년월일');

                await input.fill(birthdate);
                await input.blur();

                await expectErrorMessage(
                    input.locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]'),
                    '생년월일은 숫자로 YYYYMMDD 형식으로 입력해주세요.'
                );
            });
        }

    });


    test.describe('생년월일 변경', () => {

        test('검증 성공 상태에서 값을 변경하면 변경된 값으로 재검증된다.', async ({page}) => {
            //생년월일 검증 성공
            const input = getSignupInput(page, '생년월일');

            await input.fill('19920101');
            await input.blur();

            await expectElementCount(page, '.message', 0);

            //값 변경
            await input.fill('1990');
            await input.blur();

            await expectElementCount(page, '.message--error', 1);
        });

    });

});