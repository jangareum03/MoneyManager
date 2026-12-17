import { test, expect } from '@playwright/test';

test.beforeEach(async ({page}) => {
    await page.clock.install();

    await page.goto('/signup');
})

test.describe('회원가입 랜더링 테스트', () => {

    const fields = [
        {
            label: '아이디',
            placeholder: '아이디를 입력해주세요.',
            type: 'text'
        },
        {
            label: '비밀번호',
            placeholder: '비밀번호를 입력해주세요.',
            type: 'password'
        },
        {
            label: '비밀번호 확인',
            placeholder: '비밀번호를 재입력해주세요.',
            type: 'password'
        },
        {
            label: '이름',
            placeholder: '이름을 입력해주세요.',
            type: 'text'
        },
        {
            label: '생년월일',
            placeholder: '생년월일을 입력해주세요. (ex. 19950101)',
            type: 'text'
        },
        {
            label: '이메일',
            placeholder: '이메일을 입력해주세요.',
            type: 'email'
        }
    ];

    test('화면에 제목이 표시된다.', async ({page}) => {
        await expect(
            page.getByRole('heading', {name: '회원가입', level: 1}),
        ).toBeVisible();

        await expect(
            page.getByText('돈 매니저', {exact: true})
        ).toBeVisible();
    });

    test('화면에 입력란이 표시된다.', async ({page}) => {
        for (const field of fields) {
            const input = page.getByLabel(
                new RegExp(`^${field.label}\\*?$`)
            );

            await expect(input).toBeVisible();

            await expect(input).toHaveAttribute('placeholder', field.placeholder);

            await expect(input).toHaveAttribute('type', field.type);
        }
    });

    test('필수 입력란에 필수 입력 표시가 존재한다.', async ({page}) => {
        const requiredLabels = page.locator('.signup-page__label--required');

        await expect(requiredLabels).toHaveCount(4);

        await expect(requiredLabels).toHaveText([
            /^아이디$/,
            /^비밀번호$/,
            /^이름$/,
            /^이메일$/
        ]);

        const afterContents = await requiredLabels.evaluateAll(labels =>
            labels.map(label => getComputedStyle(label, '::after').content)
        );

        const afterColors = await requiredLabels.evaluateAll(labels =>
            labels.map(label => getComputedStyle(label, '::after').color)
        );

        expect(afterContents).toEqual(Array(4).fill('"*"'));
        expect(afterColors).toEqual(Array(4).fill('rgb(210, 24, 13)'));
    });

    test('성별 기본값이 선택된 상태로 표시된다.', async ({page}) => {
        const genderNone = page.getByRole('radio', {name: '선택없음'});
        const genderMale = page.getByRole('radio', {name: '남자'});
        const genderFemale = page.getByRole('radio', {name: '여자'});

        //라디오 표시 여부
        await expect(genderNone).toBeVisible();
        await expect(genderMale).toBeVisible();
        await expect(genderFemale).toBeVisible();

        //기본 선택 상태
        await expect(genderNone).toBeChecked();
        await expect(genderMale).not.toBeChecked();
        await expect(genderFemale).not.toBeChecked();
    });

    test('전송, 취소, 가입 버튼이 표시된다.', async ({page}) => {
        const buttons = ['전송', '취소', '가입'];

        for (const button of buttons) {
            await expect(page.getByRole('button', {name: `${button}`})).toBeVisible();
        }
    });
});


test.describe('아이디 중복 검사', () => {
    test.beforeEach(async ({ page }) => {
        await page.goto('/signup');
    });

    test('아이디를 입력하지 않고 포커스를 아웃하면 필수 메시지가 표시된다.', async ({ page }) => {
        const input = page.getByLabel('아이디');
        const message = page.getByText('아이디를 확인해주세요.');

        await input.focus();
        await input.blur();

        await expect(message).toBeVisible();
        await expect(message).toHaveClass(/message--error/);
    });

    test('중복된 아이디를 입력하면 중복 메시지가 표시된다.', async ({ page }) => {
        const input = page.getByLabel('아이디');
        const message = page.getByText('이미 사용 중인 아이디입니다.');

        await input.fill('test123');
        await input.blur();

        await expect(message).toBeVisible();
        await expect(message).toHaveClass(/message--error/);
    });

    test('사용 가능한 아이디를 입력하면 성공 메시지가 표시된다.', async ({page}) => {
        const input = page.getByLabel('아이디');
        const message = page.getByText('사용 가능한 아이디입니다.');

        await input.fill('hong123');
        await input.blur();

        await expect(message).toBeVisible();
        await expect(message).toHaveClass(/message--success/);
    });

    test('아이디 입력값을 변경하면 기존 메시지가 사라진다.', async ({ page }) => {
        const input = page.getByLabel('아이디');

        const failMessage = page.getByText('이미 사용 중인 아이디입니다.');
        const successMessage = page.getByText('사용 가능한 아이디입니다.');

        //첫번째 입력값: 사용 가능한 아이디
        await input.fill('hong123');
        await input.blur();

        await expect(successMessage).toBeVisible();

        //두번째 입력값: 사용 불가능한 아이디
        await input.fill('test123');

        await expect(successMessage).toBeHidden();

        await input.blur();

        await expect(failMessage).toBeVisible();
    });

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

        const input = page.getByLabel('아이디');

        await input.fill('hong123');
        await input.blur();

        await responsePromise;

        await input.blur();

        expect(requestCount).toBe(1);

        await input.focus();

        await expect(page.locator('.message')).toBeVisible();
    });

    test('오래된 요청보다 최신 요청의 결과를 우선 표시한다.', async ({ page }) => {
        const input = page.getByLabel('아이디');

        const failMessage = page.getByText('이미 사용 중인 아이디입니다.');
        const successMessage = page.getByText('사용 가능한 아이디입니다.');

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
                    ? '사용 가능한 아이디입니다.'
                    : '이미 사용 중인 아이디입니다.',
                    data: {
                        available: username === 'hong123'
                    }
                })
            });
        });

        //첫번째 요청
        await input.fill('hong123');
        await input.blur();

        //두번째 요청
        await input.fill('test123');
        await input.blur();

        await expect(failMessage).toBeVisible();

        await page.waitForTimeout(2500);

        await expect(failMessage).toBeVisible();
        await expect(successMessage).toBeHidden();
    });

    test('아이디 중복 확인 중 네트워크 오류가 발생하면 알럿을 표시한다.', async ({ page }) => {
        await page.route('**/api/accounts/username-availability**', async route => {
            return route.abort('failed');
        });

        const input = page.getByLabel('아이디');

        await input.fill('hong123');

        await input.blur();

        const dialog = await page.waitForEvent('dialog');

        expect(dialog.type()).toBe('alert');
        expect(dialog.message()).toBe('일시적인 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');

        await dialog.accept();
    });
});

test.describe('비밀번호 이중 확인 검사', () => {
    test.beforeEach(async ({ page }) => {
        await page.goto('/signup');
    });

    test('비밀번호를 입력하지 않고 포커스 아웃되면 필수 메시지가 표시된다.', async ({ page }) => {
        const input = page.getByLabel('비밀번호', {exact: true});

        const message = page.getByText('비밀번호를 확인해주세요.');

        await input.focus();
        await input.blur();

        await expect(message).toBeVisible();
        await expect(message).toHaveClass(/message--error/);
    });

    const invalidPasswords = [
        '123456',
        '1234567',
        '123456789012345678901',
        '1234567890123456789012'
    ];
    for(const password of invalidPasswords) {
        test(`비밀번호를 ${password.length}자로 입력하면 길이 오류 메시지가 표시된다.`, async ({ page }) => {
            const input = page.getByLabel('비밀번호', {exact: true});
            const message = page.getByText('비밀번호는 8~20자로 입력해주세요.');

            await input.fill(password);
            await input.blur();

            await expect(message).toBeVisible();
            await expect(message).toHaveClass(/message--error/);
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
            const input = page.getByLabel('비밀번호', {exact: true});
            const message = page.getByText('비밀번호는 영어, 숫자, 특수문자(!%#^*)만 조합하여 사용할 수 있습니다.');

            await input.fill(password);
            await input.blur();

            await expect(message).toBeVisible();
            await expect(message).toHaveClass(/message--error/);
        });
    }

    const validPasswords = [
        ['영문자 + 숫자', 'apple123'],
        ['영문자 + 특수문자', 'APPLE!!#'],
        ['영문자 + 숫자 + 특수문자', 'appLe12#']
    ];
    for(const [type, password] of validPasswords) {
        test(`비밀번호를 ${type} 조합으로 입력하면 메시지가 표시되지 않는다.`, async ({ page }) => {
            const input = page.getByLabel('비밀번호', {exact: true});

            await input.fill(password);
            await input.blur();

            await expect(
                page.locator('.message')
            ).toBeHidden();
        });
    }

    test('검증 후 비밀번호를 변경하면 최신 결과가 표시된다.,', async ({ page }) => {
        const input = page.getByLabel('비밀번호', {exact: true});

        const firstMessage = page.getByText('비밀번호는 8~20자로 입력해주세요.');
        const secondMessage = page.getByText('비밀번호는 영어, 숫자, 특수문자(!%#^*)만 조합하여 사용할 수 있습니다.');

        //첫번째 입력
        await input.fill('test');
        await input.blur();

        await expect(firstMessage).toBeVisible();
        await expect(firstMessage).toHaveClass(/message--error/);

        //두번째 입력
        await input.fill('test123##');
        await expect(firstMessage).toBeHidden();

        //세번째 입력
        await input.fill('12345###');
        await input.blur();

        await expect(firstMessage).toBeHidden();

        await expect(secondMessage).toBeVisible();
        await expect(secondMessage).toHaveClass(/message--error/);
    });

    test('비밀번호 검증 성공 전에 비밀번호 확인을 입력하면 비밀번호 입력영역에 오류 메시지가 표시된다.', async ({ page }) => {
        const password = page.getByLabel('비밀번호', {exact: true});
        const confirm = page.getByLabel('비밀번호 확인', {exact: true});

        //비밀번호 검사 실패
        await password.fill('test');
        await password.blur();

        //검사 실패한 비밀번호와 일치
        await confirm.fill('test');
        await confirm.blur();

        const passwordField = password.locator('..');

        await expect(password).toHaveClass(/signup-page__input--error/);
        await expect(confirm).not.toHaveClass(/signup-page__input--error/);

        await expect(
            passwordField.locator('p.message--error')
        ).toHaveCount(1);
    });

    test('비밀번호 확인을 미입력하면 필수 메시지가 표시된다.', async ({ page }) => {
        const password = page.getByLabel('비밀번호', {exact: true});
        const confirm = page.getByLabel('비밀번호 확인', {exact: true});

        const message = page.getByText('비밀번호가 일치하지 않습니다.');

        await password.fill('test1234!!');
        await password.blur();

        await confirm.fill('');
        await confirm.blur();

        await expect(message).toBeVisible();
        await expect(message).toHaveClass(/message--error/);
    });

    test('비밀번호와 비밀번호가 일치하지 않으면 오류 메시지가 표시된다.', async ({ page }) => {
        const password = page.getByLabel('비밀번호', {exact: true});
        const confirm = page.getByLabel('비밀번호 확인', {exact: true});

        const message = page.getByText('비밀번호가 일치하지 않습니다.');

        await password.fill('test1234!!');
        await confirm.fill('test');

        await confirm.blur();

        await expect(message).toBeVisible();
        await expect(message).toHaveClass(/message--error/);
    });

    test('비밀번호와 비밀번호가 일치하면 성공 메시지가 표시된다.', async ({ page }) => {
        const password = page.getByLabel('비밀번호', {exact: true});
        const confirm = page.getByLabel('비밀번호 확인', {exact: true});

        const message = page.getByText('비밀번호가 일치합니다.');

        await password.fill('test1234!!');
        await confirm.fill('test1234!!');

        await confirm.blur();

        await expect(message).toBeVisible();
        await expect(message).toHaveClass(/message--success/);
    });

});

test.describe('이메일 중복 확인 테스트', () => {

    test.beforeEach(async ({ page }) => {
        await page.goto('/signup');
    })

    test('이메일을 입력하지 않고 전송 버튼을 클릭하면 오류 메시지가 표시된다.', async ({ page }) => {
        const email = page.getByLabel('이메일', {exact: true});

        const message = page.getByText("이메일을 확인해주세요.");

        await email.fill('');
        await page.getByRole('button', {name: '전송'}).click();

        await expect(message).toBeVisible();
        await expect(message).toHaveClass(/message--error/);
    });

    const emailFormats = [
        ["전체에 특수문자 2개", "apple12@exa@mple.com"],
        ["전체에 마핌표가 미입력", "test@examplecom"],
        ["로컬파트에 한글을 입력", "한글@example.com"],
        ["로컬파트에 !를 입력", "apple!12@example.com"],
        ["도메인파트에 한글을 입력", "test@example가.comㄱ"],
        ["도메인파트 끝이 마침표로 입력", "test@example.com."]
    ];
    for(const [format, value] of emailFormats) {
        test(`이메일 ${format}하고 전송 버튼을 클릭하면 오류 메시지가 표시된다.`, async ({ page }) => {
            const email = page.getByLabel('이메일', {exact: true});
            const message = page.getByText('이메일 형식에 맞게 입력해주세요.');

            await email.fill(value);
            await page.getByRole('button', {name: '전송'}).click();

            await expect(message).toBeVisible();
            await expect(message).toHaveClass(/message--error/);
        });
    }

    test('이메일 확인 실패 후 값을 변경하면 오류 메시지가 표시되지 않는다.', async ({ page }) => {
        const email = page.getByLabel('이메일', {exact: true});
        const message = page.getByText('이메일 형식에 맞게 입력해주세요.');

        await email.fill('test');
        await page.getByRole('button', {name: '전송'}).click();

        await expect(message).toBeVisible();

        await email.fill('test@example.com');

        await expect(message).toBeHidden();
    });

    test('증복된 이메일을 입력하고 전송 버튼을 클릭하면 오류 메시지가 표시된다.', async ({ page }) => {
        const email = page.getByLabel('이메일', {exact: true});
        const message = page.getByText('이미 사용 중인 이메일입니다.');

        await email.fill('test@test.com');
        await page.getByRole('button', {name: '전송'}).click();

        await expect(message).toBeVisible();
        await expect(message).toHaveClass(/message--error/);
    });

});

test.describe('이메일 전송 테스트', () => {

    test.beforeEach(async ({ page }) => {
        await page.route('**/api/accounts/email-availability', async route => {
            await route.fulfill({
                status: 200,
                contentType : 'application/json',
                body: JSON.stringify({
                    code: null,
                    message: null,
                    data: {
                        "available" : true
                    }
                })
            });
        });
    });

    test('전송에 성공하면 성공 메시지와 함께 인증코드 입력필드가 표시된다.', async ({ page }) => {
        //given
        await page.route('**/api/email-verifications', async route => {
            await route.fulfill({
                status: 200,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: "입력하신 이메일로 인증번호를 전송했습니다. 이메일을 확인해주세요."
                })
            });
        });

        const email = page.getByLabel('이메일', {exact: true});
        const button = page.getByRole('button', {name: '전송'});

        await email.fill('test123@example.com');
        await button.click();

        //요소 비활성화
        await expect(button).toBeDisabled();
        await expect(email).toBeDisabled();

        //문구 확인
        const message = page.getByText('입력하신 이메일로 인증번호를 전송했습니다. 이메일을 확인해주세요.');

        await expect(message).toBeVisible();
        await expect(message).toHaveClass(/message--success/);

        //인증코드 입력필드 확인
        const codeInput = page.getByPlaceholder('인증코드를 입력해주세요.');

        await expect(codeInput).toBeVisible();
        await expect(codeInput).toHaveClass(/signup-page__input/);

        //타이머 확인
        const timer = page.locator('#timer');

        await expect(timer).toBeVisible();
        await expect(timer).toHaveClass(/signup-page__timer/);

        await expect(timer).toHaveText(/^\d{2}:\d{2}$/);
        await expect(timer).toHaveText('10:00');
        await expect(timer).toHaveText('09:59', {timeout: 1000});
    });

    test.only('이메일 인증시간이 만료되면 인증번호 입력필드와 타이머가 제거된다.', async ({ page }) => {
        await page.route('**/api/email-verifications', async route => {
            await route.fulfill({
                status: 200,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: "입력하신 이메일로 인증번호를 전송했습니다. 이메일을 확인해주세요."
                })
            });
        });

        const email = page.getByLabel('이메일', {exact: true});
        const button = page.getByRole('button', {name: '전송'});

        await email.fill('test123@example.com');
        await button.click();

        const timer = page.locator('#timer');
        await expect(timer).toBeVisible();

        //타이머 시작
        await page.clock.pauseAt(new Date());

        await page.clock.runFor('10:01');

        await expect(timer).toHaveCount(0);
        await expect(page.locator('.signup-page__code-group')).toHaveCount(0);

        await expect(page.getByText('인증시간이 만료되었습니다. 인증코드를 다시 요청해주세요.')).toBeVisible();
    });

    test('발송 불가한 이메일을 입력하면 실패 메시지가 표시된다.', async ({ page }) => {
       //given
        const message = '입력하신 이메일로 인증번호를 전송할 수 없습니다. 다른 이메일로 진행해주세요.';

        await page.route('**/api/email-verifications', async route => {
            await route.fulfill({
                status: 422,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: message,
                    code: 'API_REJECTED'
                })
            });
        });

        //when
        const email = page.getByLabel('이메일', {exact: true});
        const button = page.getByRole('button', {name: '전송'});

        await email.fill('test123@example.com');
        await button.click();

        //then
        await expect(page.getByText(message)).toBeVisible();
        await expect(page.getByText(message)).toHaveClass(/message--error/);
    });

    test('이메일 전송 최대 횟수 초과 상태에서 전송 버튼 클릭하면 이메일을 입력할 수 없다.', async ({ page }) => {
        //given
        const message = '인증번호 발송 횟수를 초과했습니다. 5분 후 다시 시도해주세요.';

        await page.route('**/api/email-verifications', async route => {
            await route.fulfill({
                status: 422,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: message,
                    code: 'LIMIT_EXCEEDED'
                })
            });
        });

        //when
        const email = page.getByLabel('이메일', {exact: true});
        const button = page.getByRole('button', {name: '전송'});

        await email.fill('test123@example.com');
        await button.click();

        //then
        await expect(page.getByText(message)).toBeVisible();
        await expect(page.getByText(message)).toHaveClass(/message--error/);

        //이메일 입력필드 및 버튼 비활성화
        await expect(email).toBeDisabled();
        await expect(button).toBeDisabled();
    });

    test('이메일 발송 실패하면 알럿 표시 후 이메일 입력필드에 포커스 된다.', async ({ page }) => {
        //given
        const message = '일시적인 오류가 발생했습니다. 잠시 후 다시 시도해주세요.';

        await page.route('**/api/email-verifications', async route => {
            await route.fulfill({
                status: 500,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: message,
                    code: 'API_ERROR'
                })
            });
        });

        //when
        const email = page.getByLabel('이메일', {exact: true});
        const button = page.getByRole('button', {name: '전송'});

        await email.fill('test123@example.com');
        await button.click();

        //then
        page.once('dialog', async dialog => {
            expect(dialog.message()).toBe(message);

            await dialog.accept();
        });

        await expect(email).toHaveClass(/signup-page__input--error/);
        await expect(page.getByText(message)).toBeHidden();
    });

});

test.describe('이메일 인증번호 검증 테스트', () => {

    test.beforeEach(async ({ page }) => {
        //이메일 중복 검사
        await page.route('**/api/accounts/email-availability', async route => {
            await route.fulfill({
                status: 200,
                contentType : 'application/json',
                body: JSON.stringify({
                    code: null,
                    message: null,
                    data: {
                        "available" : true
                    }
                })
            });
        });

        //이메일 전송
        await page.route('**/api/email-verifications', async route => {
            await route.fulfill({
                status: 200,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: "입력하신 이메일로 인증번호를 전송했습니다. 이메일을 확인해주세요."
                })
            });
        });

        const email = page.getByLabel('이메일', {exact: true});
        const button = page.getByRole('button', {name: '전송'});

        await email.fill('test123@example.com');
        await button.click();
    });

    test('인증번호를 일치하게 입력하고 포커스 아웃하면 성공 메시지가 표시된다.', async ({ page }) => {
        //인증번호 검증 api
        const message = '이메일 인증이 완료되었습니다.';

        await page.route('**/api/email-verifications/confirmations', async route => {
            await route.fulfill({
                status: 200,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: message
                })
            });
        });

        const code = page.locator('.signup-page__code-group .signup-page__input');

        await code.fill('123456');
        await code.blur();

        //메시지 확인
        await expect(page.getByText(message)).toBeVisible();
        await expect(page.getByText(message)).toHaveClass(/message--success/);

        await expect(page.locator('.signup-page__input--error')).toHaveCount(0);

        await expect(page.locator('.signup-page__input--success')).toHaveCount(1);
        await expect(page.locator('.message')).toHaveCount(1);
    });

    test('인증번호를 일치하게 입력하고 포커스 아웃하면 인증번호 입력필드와 타이머가 제거된다.', async ({ page }) => {
        //인증번호 검증 api
        const message = '이메일 인증이 완료되었습니다.';

        await page.route('**/api/email-verifications/confirmations', async route => {
            await route.fulfill({
                status: 200,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: message
                })
            });
        });

        const code = page.locator('.signup-page__code-group .signup-page__input');

        await code.fill('123456');
        await code.blur();

        await expect(page.locator('.signup-page__code-group')).toBeHidden();
        await expect(page.locator('.signup-page__code-group')).toHaveCount(0);

        await expect(page.locator('#timer')).toHaveCount(0);
    });

    test('인증번호 미입력하고 포커스 아웃하면 오류 메시지가 표시된다.', async ({ page }) => {
        const code = page.locator('.signup-page__code-group .signup-page__input');
        const message = page.getByText('인증코드를 확인해주세요.');

        await code.fill('');
        await code.blur();

        await expect(message).toBeVisible();
        await expect(message).toHaveClass(/message--error/);
    });

    const codes = [
        ['소문자 영어 + 숫자 조합', 'a1b2c3'],
        ['대문자 영어 + 숫자 조합', '124ABC'],
        ['특수문자 + 숫자 조합', '123$#6'],
        ['숫자 1자리', '1'],
        ['숫자 5자리', '12345'],
        ['숫자 7자리', '1234567']
    ];
    for(const [type, value] of codes) {
        test(`인증번호를 ${type} 입력하고 포커스 아웃하면 오류 메시지가 표시된다.`, async ({ page }) => {
            const code = page.locator('.signup-page__code-group .signup-page__input');
            const message = page.getByText('인증코드는 6자리 숫자여야 합니다.');

            await code.fill(value);
            await code.blur();

            await expect(message).toBeVisible();
            await expect(message).toHaveClass(/message--error/);
        });
    }

    test('인증번호를 불일치하게 입력하고 포커스 아웃하면 실패 메시지가 표시된다.', async ({ page }) => {
        //인증번호 검증 api
        const message = '인증코드가 일치하지 않습니다. 다시 확인해주세요.';

        await page.route('**/api/email-verifications/confirmations', async route => {
            await route.fulfill({
                status: 422,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: message,
                    code: 'MISMATCH'
                })
            });
        });

        const code = page.locator('.signup-page__code-group .signup-page__input');

        await code.fill('123456');
        await code.blur();

        await expect(page.getByText(message)).toBeVisible();
        await expect(page.getByText(message)).toHaveClass(/message--error/);
    });

    test('인증번호를 만료된 번호로 입력하고 포커스 아웃하면 실패 메시지가 표시된다.', async ({ page }) => {
        //인증번호 검증 api
        const message = '인증시간이 만료되었습니다. 인증코드를 다시 요청해주세요.';

        await page.route('**/api/email-verifications/confirmations', async route => {
            await route.fulfill({
                status: 422,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: message,
                    code: 'DATA_EXPIRED'
                })
            });
        });

        const code = page.locator('.signup-page__code-group .signup-page__input');

        await code.fill('123456');
        await code.blur();

        await expect(page.getByText(message)).toBeVisible();
        await expect(page.getByText(message)).toHaveClass(/message--error/);
    });

    test('인증번호를 만료된 번호로 입력하고 포커스 아웃하면 인증번호 입력필드가 제거된다.', async ({ page }) => {
        //인증번호 검증 api
        const message = '인증시간이 만료되었습니다. 인증코드를 다시 요청해주세요.';

        await page.route('**/api/email-verifications/confirmations', async route => {
            await route.fulfill({
                status: 422,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: message,
                    code: 'DATA_EXPIRED'
                })
            });
        });

        const code = page.locator('.signup-page__code-group .signup-page__input');

        await code.fill('123456');
        await code.blur();

        await expect(page.locator('.signup-page__code-group')).toHaveCount(0);
    });

    test('인증번호를 만료된 번호로 입력하고 포커스 아웃하면 이메일 입력필드와 전송버튼이 활성화된다.', async ({ page }) => {
        //인증번호 검증 api
        const message = '인증시간이 만료되었습니다. 인증코드를 다시 요청해주세요.';

        await page.route('**/api/email-verifications/confirmations', async route => {
            await route.fulfill({
                status: 422,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: message,
                    code: 'DATA_EXPIRED'
                })
            });
        });

        const code = page.locator('.signup-page__code-group .signup-page__input');

        await code.fill('123456');
        await code.blur();

        await expect(page.getByLabel('이메일', {exact: true})).toBeEnabled();
        await expect(page.getByRole('button', {name: '전송'})).toBeEnabled();
    });

    test('인증번호 검증을 실패한 상태에서 인증번호를 동일하게 입력하고 포커스 아웃하면 인증이 성공한다.', async ({ page }) => {
        await page.route('**/api/email-verifications/confirmations', async route => {
            await route.fulfill({
                status: 200,
                contentType: 'application/json',
                body: JSON.stringify({
                    message: '이메일 인증이 완료되었습니다.'
                })
            });
        })

        const code = page.locator('.signup-page__code-group .signup-page__input');

        //첫번째 시도 실패
        await code.fill('12345!');
        await code.blur();

        await expect(page.locator('.message--error')).toHaveCount(1);

        //두번째 시도 성공
        await code.fill('123456');
        await code.blur();

        await expect(page.locator('.message--success')).toHaveCount(1);
        await expect(page.locator('.message--error')).toHaveCount(0);
    });

});