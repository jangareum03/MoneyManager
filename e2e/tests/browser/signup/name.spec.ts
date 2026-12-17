import { test} from '@playwright/test';
import {getSignupInput} from "../../helper/signup-locators";
import {expectElementCount, expectErrorMessage} from "../../helper/signup-assertions";
import {checkName} from "../../helper/auth";

const invalidLengths = [
    '한',
    '가나다라마바',
    '가나다라마바사'
];

const invalidFormats = [
    ['영문자', 'abc'],
    ['숫자', '123'],
    ['한자', '金二廩'],
    ['한자 + 한글', '博이름']
];

test.beforeEach(async ({page}) => {
    await page.goto('/signup');
});

test.describe('이름 입력필드', () => {
    
    test.describe('최초 입력',  () => {
        
        test('이름을 입력하지 않고 포커스 아웃하면 필수 메시지가 표시된다.', async ({page}) => {
            const input = getSignupInput(page, '이름');

            await input.focus();
            await input.blur();
            
            await expectErrorMessage(
                input.locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]'),
                '이름을 확인해주세요.'
            );

        });

        for(const name of invalidLengths) {
            test(`이름을 ${name.length}자로 입력하면 길이 오류 메시지가 표시된다.`, async ({page}) => {
                const input = getSignupInput(page, '이름');

                await input.fill(name);
                await input.blur();

                await expectErrorMessage(
                    input.locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]'),
                    '이름은 2~5자로 입력해주세요.'
                );
            });
        }

        for(const [type, name] of invalidFormats) {
            test(`이름을 ${type}로 입력하면 형식 오류 메시지가 표시된다.`, async ({page}) => {
                const input = getSignupInput(page, '이름');

                await input.fill(name);
                await input.blur();

                await expectErrorMessage(
                    input.locator('xpath=ancestor::div[contains(@class, "signup__input-wrap")]'),
                    '이름은 한글만 사용할 수 있습니다.'
                );
            });
        }

        test('이름을 유효하게 입력하면 오류 메시지가 표시되지 않는다.', async ({page}) => {
            const input = getSignupInput(page, '이름');

            await input.fill('홍길동');
            await input.blur();

            await expectElementCount(page, '.message', 0);
        });
    });


    test.describe('이름 변경', () => {

        test('이름 검증 성공 상태에서 이름을 변경하면 변경된 값으로 재검증된다.', async ({page}) => {
            //이름 검증 성공
            await checkName(page, '홍길동');
            await expectElementCount(page, '.message', 0);

            await checkName(page, '가나다라마바');

            await expectElementCount(page, '.message--error', 1);
        });

    });

});