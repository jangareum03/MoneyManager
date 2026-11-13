//----------[ ▼ 상수 및 상태를 선언합니다. ]----------

//정규식 및 고정 설정값
const passwordRegex = /^(?:(?=.*[A-Za-z])(?=.*[0-9])|(?=.*[A-Za-z])(?=.*[!#%^*]))[A-Za-z0-9!#%^*]{8,20}$/;
const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9-]+(?:\.[a-zA-Z0-9-]+)+$/;

//회원가입 가능 여부
const canSignup = {
    id: false,
    pwd: false,
    name: false,
    email: false
};

//입력 상태
const passwordState = {
    valid: false,
    confirm: false
};

//이전 입력값 및 요청 관리
let lastUsername = null;
let usernameController = null;


//----------[ ▼ 초기화 및 이벤트를 연결합니다. ]----------
document.addEventListener("DOMContentLoaded", initSignupPage);

function initSignupPage() {
    bindInputEvents();
    bindButtonEvents();
}

//----------[ ▼ 입력 이벤트를 등록합니다. ]----------
function bindInputEvents() {
    document.addEventListener("focusout", handleInputFocusOut);
    document.addEventListener("input", handleInputChange);
}

//----------[ ▼ 버튼 이벤트를 등록합니다. ]----------
function bindButtonEvents() {
    document.addEventListener("click", handleButtonClick);
}

//----------[ ▼ 입력란의 포커스 아웃 이벤트를 연결합니다. ]----------
async function handleInputFocusOut(event) {
    const input = event.target;

    if(!input.matches(".signup-page__input")) {
        return;
    }

    switch (input.id) {
        case "username":
            await handleUsernameBlur(event);
            break;
        case "password":
            handlePasswordBlur(event);
            break;
        case "re-password":
            handlePasswordConfirmBlur(event);
            break;
    }
}

//----------[ ▼ 입력란의 변경 이벤트를 연결합니다. ]----------
function handleInputChange(event) {
    const input = event.target;

    if(!input.matches(".signup-page__input")) {
        return;
    }

    switch (input.id) {
        case "username":
            hideFieldMessage(input.closest('.signup-page__field'));

            handleUsernameChange(event);
            break;
        case "password":
        case "re-password":
            canSignup.pwd = false;

            hideFieldMessage(input.closest('.signup-page__field'));
            break;
        case "email":
            hideFieldMessage(input.closest('.signup-page__field'));
            break;
    }
}

//----------[ ▼ 버튼 클릭 이벤트를 연결합니다. ]----------
function handleButtonClick(event) {
    const button = event.target.closest('button');

    if(!button) {
        return;
    }

    switch (button.dataset.action) {
        case 'send-verification' :
            handleSendVerification(button);
            break;
    }
}

//----------[ ▼ 아이디 입력란 값 변경 이벤트를 처리합니다. ]----------
function handleUsernameChange() {
    canSignup.id = false;
    lastUsername = null;

    //진행 중인 중복 확인 요청 취소
    usernameController?.abort();
    usernameController = null;
}

//----------[ ▼ 아이디 입력란 포커스 아웃 이벤트를 처리합니다. ]----------
async function handleUsernameBlur(event) {
    const input = event.target;
    const value = input.value.trim();
    const field = input.closest('.signup-page__field');

    //아이디 미입력
    if(value === "") {
        lastUsername = null;

        showFieldMessage(field, Message.page("usernameRequired"));
        return;
    }

    //기존값과 동일하면 종료
    if(value === lastUsername) {
        return;
    }

    await checkDuplicateUsername(value, field, input);
}

//----------[ ▼ 아이디 중복 확인 API를 호출합니다. ]----------
async function checkDuplicateUsername(username, field, input) {
    usernameController?.abort();

    const controller = new AbortController();
    usernameController = controller;

    try{
        const promise = await fetchUsernameAvailability(username, controller.signal);
        const response = await promise.json();

        //오래된 요청이면 무시
        if(usernameController !== controller || input.value.trim() !== username) {
            return;
        }

        handleUsernameResponse(promise, response, field);
    }catch(error) {
        if(error.name === "AbortError") return;

        showAlert(Message.page('networkError'), field);
    }finally {
        if(usernameController === controller) {
            usernameController = null;
        }
    }
}

//----------[ ▼ 아이디 사용 가능 여부 API를 호출합니다. ]----------
async function fetchUsernameAvailability(username, signal) {
    const params = new URLSearchParams({username});

    return await fetch(
        `/api/accounts/username-availability?${params}`,
        {
            headers: {
                'Accept': 'application/json',
            },
            signal
        }
    );
}

//----------[ ▼ 아이디  사용 가능 여부 API 응답을 처리합니다. ]----------
function handleUsernameResponse(promise, response, field) {
    if (promise.ok && response.success === true) {
        const result = response.data;
        const type = result.available ? 'success' : 'error';

        showFieldMessage(field, response.message, type);

        lastUsername = result.available ? lastUsername : null;

        canSignup.id = type === 'success';

        return;
    }

    if(promise.status === 400 && response.success === false) {
        showFieldMessage(field, response.message);
    }
}

//----------[ ▼ 비밀번호 입력란 포커스 아웃 이벤트를 처리합니다. ]----------
function handlePasswordBlur(event) {
    const input = event.target;

    validatePasswordField(input);
}

//----------[ ▼ 비밀번호 검증 및  메시지를 처리합니다. ]----------
function validatePasswordField(input) {
    const field = input.closest('.signup-page__field');

    const message = validatePassword(input.value);

    passwordState.valid = message === null;

    if(message) {
        showFieldMessage(field, message);
        return;
    }

    hideFieldMessage(field);
}

//----------[ ▼ 비밀번호 형식을 검사합니다. ]----------
function validatePassword(password) {
    if(password === "") {
        return Message.page("passwordRequired");
    }

    if(!isValidPasswordLength(password)) {
        return Message.page("passwordLength");
    }

    if(!isValidPasswordFormat(password)) {
        return Message.page("passwordFormat");
    }

    return null;
}

//----------[ ▼ 비밀번호 길이를 검사합니다. ]----------
function isValidPasswordLength(password) {
    return password.length >= 8 && password.length <= 20;
}

//----------[ ▼ 비밀번호 형식을 검사합니다. ]----------
function isValidPasswordFormat(password) {
    return passwordRegex.test(password);
}

//----------[ ▼ 비밀번호 확인 입력란 포커스 아웃 이벤트를 연결합니다. ]----------
function handlePasswordConfirmBlur(event) {
    //비밀번호 검증 실패 상태
    if(!passwordState.valid) {
        validatePasswordField(document.getElementById('password'));
        return;
    }

    const input = event.target;
    const field = input.closest('.signup-page__field');

    //비밀번호 일치여부
    const isMatch = validatePasswordConfirm();
    if(isMatch) {
        showFieldMessage(field, Message.page('passwordMatch'), 'success');
    }else {
        showFieldMessage(field, Message.page('passwordMismatch'));
    }
}

//----------[ ▼ 비밀번호 일치 여부를 확인합니다. ]----------
function validatePasswordConfirm() {
    const password = document.getElementById("password").value;
    const confirm = document.getElementById("re-password").value;

    canSignup.pwd = password === confirm;

    return canSignup.pwd;
}

//----------[ ▼ 전송 버튼 클릭 이벤트를 처리합니다. ]----------
async function handleSendVerification(button) {
    const email = button.previousElementSibling;
    const field = email.closest('.signup-page__field');

    const message = validateEmail(email.value);

    if (message) {
        showFieldMessage(field, message);
        return;
    }

    //이메일 중복 여부 확인
    const response = await fetchEmailAvailability(email.value);
    const data = await response.json();

    //유효성 검사 실패
    if(response.status === 400 || response.ok && data.available === false) {
        showFieldMessage(field, data.message);
        return;
    }

    await startEmailSending(email, button);
}

//----------[ ▼ 이메일을 검사합니다. ]----------
function validateEmail(email) {
    if(email.trim() === "") {
        return Message.page("emailRequired");
    }

    if(!isValidEmailFormat(email)) {
        return Message.page("emailFormat");
    }

    return null;
}

//----------[ ▼ 이메일 형식을 검사합니다. ]----------
function isValidEmailFormat(email) {
    return emailRegex.test(email);
}

//----------[ ▼ 이메일 사용 가능 여부 API를 호출합니다. ]----------
async function fetchEmailAvailability(email){
    const params = new URLSearchParams({email});

    return await fetch(
        `/api/accounts/email-availability?${params}`,
        {
            headers: {
                'Accept': 'application/json',
            }
        }
    );
}

//----------[ ▼ 이메일 인증코드 전송을 시작합니다. ]----------
async function startEmailSending(email, button) {
    const field = email.closest('.signup-page__field');

    const response = await sendEmailCode(email.value);
    const data = await response.json();

    if(!response.ok) {
        if(response.status === 422 && data.code === 'LIMIT_EXCEEDED') {
            email.disabled = true;
            button.disabled = true;
        }

        if(response.status === 500) {
            showAlert(data.message, field);

            return;
        }

        showFieldMessage(field, data.message);
        return;
    }

    //버튼과 입력란 비활성화
    email.disabled = true;
    button.disabled = true;

    showFieldMessage(field, data.message, 'success');

    showEmailCodeForm();
}

//----------[ ▼ 인증코드 전송 API를 호출합니다. ]----------
async function sendEmailCode(email) {
    const request = {
        email: email
    };

    return await fetch(
        '/api/email-verifications',
        {
            method: 'POST',
            headers: {
               'Accept': 'application/json',
            },
            body: JSON.stringify(request),
        }
    );
}

//----------[ ▼ 메시지를 보여줍니다. ]----------
function showFieldMessage(field, text, type="error") {
    MessageUI.show(field, text, type);

    setInputState(field, type);
}

//----------[ ▼ 메시지를 숨깁니다. ]----------
function hideFieldMessage(field) {
    MessageUI.hide(field);
    clearInputState(field);
}

//----------[ ▼ 알럿을 보여줍니다. ]----------
function showAlert(text, field) {
    alert(text);
    clearInputState(field);

    ClassUtil.add(
        field.querySelector('.signup-page__input'),
        'signup-page__input--error',
    );
}

//----------[ ▼ 입력란 상태를 설정합니다. ]----------
function setInputState(field, type) {
    const inputs = field.querySelectorAll('.signup-page__input');

    inputs.forEach(input => {
        ClassUtil.remove(input, 'signup-page__input--error');
        ClassUtil.remove(input, 'signup-page__input--success');

        ClassUtil.add(input, `signup-page__input--${type}`);
    });
}

//----------[ ▼ 입력란 상태를 초기화합니다. ]----------
function clearInputState(field) {
    const inputs = field.querySelectorAll('.signup-page__input');

    inputs.forEach(input => {
        ClassUtil.remove(input, 'signup-page__input--error');
        ClassUtil.remove(input, 'signup-page__input--success');
    });
}