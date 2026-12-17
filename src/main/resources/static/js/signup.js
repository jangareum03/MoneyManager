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

//타이머
let timerId = null;
let unlockTimerId = null;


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

    if(!(input instanceof HTMLInputElement) || !input.matches(".signup-page__input")) {
        return;
    }

    if(input.matches(".signup-page__code-group .signup-page__input")) {
        await handleVerificationCodeBlur(event);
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
            removeFieldMessage(input.closest('.signup-page__field'));

            handleUsernameChange(event);
            break;
        case "password":
        case "re-password":
            canSignup.pwd = false;

            removeFieldMessage(input.closest('.signup-page__field'));
            break;
        case "email":
            removeFieldMessage(input.closest('.signup-page__field'));
            break;
    }
}

//----------[ ▼ 버튼 클릭 이벤트를 연결합니다. ]----------
async function handleButtonClick(event) {
    const button = event.target.closest('button');

    if(!button) {
        return;
    }

    switch (button.dataset.action) {
        case 'send-verification' :
            await handleSendVerification(button);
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
    const username = input.value.trim();
    const field = input.closest('.signup-page__field');

    //아이디 미입력
    if(!username) {
        lastUsername = null;

        renderFieldMessage(field, Message.page("usernameRequired"));
        return;
    }

    //기존값과 동일하면 종료
    if(username === lastUsername) {
        return;
    }

    await checkDuplicateUsername(username, input);
}

//----------[ ▼ 아이디 중복 확인 API를 호출합니다. ]----------
async function checkDuplicateUsername(username, input) {
    const field = input.parentElement;

    usernameController?.abort();

    const controller = new AbortController();
    usernameController = controller;

    try{
        const response = await fetchUsernameAvailability(username, controller.signal);

        //오래된 요청이면 무시
        if(usernameController !== controller || input.value.trim() !== username) {
            return;
        }

        await handleUsernameResponse(response, field);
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
async function handleUsernameResponse(response, field) {
    const {message, data} = await response.json();

    if (response.ok && data) {
        const type = data.available ? 'success' : 'error';

        renderFieldMessage(field, message, type);

        lastUsername = data.available ? lastUsername : null;

        canSignup.id = data.available;

        return;
    }

    if(response.status === 400) {
        renderFieldMessage(field, message);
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
        renderFieldMessage(field, message);
        return;
    }

    removeFieldMessage(field);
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
        renderFieldMessage(field, Message.page('passwordMatch'), 'success');
    }else {
        renderFieldMessage(field, Message.page('passwordMismatch'));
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
        renderFieldMessage(field, message);
        return;
    }

    //이메일 중복 여부 확인
    const response = await fetchEmailAvailability(email.value);
    const responseBody = await response.json();
    const availabilityResult = responseBody.data;

    //유효성 검사 실패
    const isInvalidEmail = response.status === 400;
    const isEmailUnavailable = response.ok && !availabilityResult.available;
    if(isInvalidEmail || isEmailUnavailable) {
        renderFieldMessage(field, responseBody.message);
        return;
    }

    await startEmailSending(email);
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
async function startEmailSending(email) {
    const field = email.closest('.signup-page__field');

    const response = await sendEmailCode(email.value);
    const {message, code} = await response.json();

    if(!response.ok) {
        if(response.status === 422 && code === 'LIMIT_EXCEEDED') {
            setEmailFieldDisabled(true);

            unlockTimerId = setTimeout(() => {
                setEmailFieldDisabled(false);

                unlockTimerId = null;
            }, 1000 * 60 * 5);
        }

        if(response.status === 500) {
            showAlert(message, field);

            return;
        }

        renderFieldMessage(field, message);
        return;
    }

    //버튼과 입력란 비활성화
    setEmailFieldDisabled(true);

    renderEmailCodeForm(field);
    renderFieldMessage(field, message, 'success');

    startTimer(600);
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

//----------[ ▼ 인증코드 입력 요소를 표시합니다. ]----------
function renderEmailCodeForm(parent) {
    //그룹 생성
    const group = document.createElement('div');
    group.className = 'signup-page__code-group';

    //이메일 인증코드 필드 생성
    const codeInput = createEmailCodeInput();

    //타이머 생성
    const timer = createTimer();

    //생성한 요소 추가
    group.appendChild(codeInput);
    group.appendChild(timer);

    //화면에 추가
    parent.appendChild(group);
}

//----------[ ▼ 인증번호 필드를 생성합니다. ]----------
function createEmailCodeInput() {
    const input = document.createElement('input');

    input.type = 'text';
    input.className = 'signup-page__input';
    input.dataset.element = 'email-code';

    input.placeholder = '인증코드를 입력해주세요.';

    return input;
}

//----------[ ▼ 타이머를 생성합니다. ]----------
function createTimer() {
    const timer = document.createElement('output');

    timer.id = 'timer';
    timer.className = 'signup-page__timer';

    return timer;
}

//----------[ ▼ 타이머를 시작합니다. ]----------
function startTimer(during) {
    clearInterval(timerId);

    const timer = document.getElementById('timer');

    timerId = setInterval(() => {
        const minutes = Math.floor(during / 60);
        const seconds = during % 60;

        timer.textContent =
            `${String(minutes).padStart(2, '0')}:`
        + `${String(seconds).padStart(2, '0')}`;

        during--;

        if(during <= 0) {
            clearInterval(timerId);
            timerId = null;

            handleTimerExpired();
        }
    }, 1000);
}

//----------[ ▼ 인증번호 타이머 만료를 처리합니다. ]----------
function handleTimerExpired() {
    const field = document.querySelector('.signup-page__email-group').parentElement;

    removeVerificationCodeField();
    renderFieldMessage(field, Message.page("codeExpired"));

    setEmailFieldDisabled(false);
}

//----------[ ▼ 인증번호 입력란 포커스 아웃 이벤트를 처리합니다. ]----------
async function handleVerificationCodeBlur(event) {
    const input = event.target;
    const code = input.value.trim();
    const field = input.closest('.signup-page__field');

    //입력값 검증
    if(!code) {
        renderFieldMessage(field, Message.page("codeRequired"));
        return;
    }

    if(!/^\d{6}$/.test(code)) {
        renderFieldMessage(field, Message.page("codeFormat"));
        return;
    }

    //인증번호 검증 API 호출
    const email = document.getElementById('email');
    const response = await validateEmailCode(email.value, code);
    const data = await response.json();

    //서버 응답 처리
    if(response.ok) {
        handleVerificationSuccess(field, data.message);
        return;
    }

    if(response.status === 422) {
        handleVerificationFailure(field, data, email);
        return;
    }

    if(response.status === 400) {
        renderFieldMessage(field, data.message);
    }
}

//----------[ ▼ 인증번호 검증 API를 호출합니다. ]----------
async function validateEmailCode(email, code) {
    return fetch(
        '/api/email-verifications/confirmations', {
            method: 'POST',
            headers: {
                'Accept': 'application/json'
            },
            body: JSON.stringify({
                email: email,
                code: code
            })
        }
    );
}

//----------[ ▼ 이메일 인증 성공을 처리합니다. ]----------
function handleVerificationSuccess(field, message) {
    removeVerificationCodeField();
    renderFieldMessage(field, message, 'success');
}

//----------[ ▼ 이메일 인증 실패를 처리합니다. ]----------
function handleVerificationFailure(field, data, email) {
    const {code, message} = data;

    if(code === 'DATA_EXPIRED') {
        handleVerificationExpired(email);
    }

    renderFieldMessage(field, message);
}

//----------[ ▼ 이메일 인증번호 만료를 처리합니다. ]----------
function handleVerificationExpired(email) {
    removeVerificationCodeField();

    email.disabled = false;
    document.querySelector('[data-action="send-verification"]').disabled = false;
}

//----------[ ▼ 이메일 인증번호 입력필드 를 제거합니다. ]----------
function removeVerificationCodeField() {
    document.querySelector('.signup-page__code-group').remove();
}

//----------[ ▼ 이메일 입력필드와 전송 버튼 상태를 변경합니다. ]----------
function setEmailFieldDisabled(disabled) {
    document.querySelector('#email').disabled = disabled;
    document.querySelector('[data-action="send-verification"]').disabled = disabled;
}

//----------[ ▼ 메시지를 보여줍니다. ]----------
function renderFieldMessage(field, text, type="error") {
    MessageUI.render(field, text, type);

    setInputState(field, type);
}

//----------[ ▼ 메시지를 숨깁니다. ]----------
function removeFieldMessage(field) {
    MessageUI.remove(field);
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