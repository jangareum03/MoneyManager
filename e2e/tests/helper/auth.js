import {getDuplicationButton, getSignupInput} from "./signup-locators";

export async function checkUsernameDuplication(page, value) {
    const username = getSignupInput(page, '아이디');

    await username.fill(value);
    await getDuplicationButton(page).click();
}

export async function checkPassword(page, value) {
    const password = getSignupInput(page, '비밀번호');
    const confirm = getSignupInput(page, '비밀번호 확인');

    await password.fill(value);
    await password.blur();

    await confirm.fill(value);
    await password.blur();
}

export async function checkName(page, value) {
    const name = getSignupInput(page, '이름');

    await name.fill(value);
    await name.blur();
}