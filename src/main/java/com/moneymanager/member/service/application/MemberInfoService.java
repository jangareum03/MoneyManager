package com.moneymanager.member.service.application;

import com.github.f4b6a3.ulid.UlidCreator;
import com.moneymanager.global.annotation.WorkLog;
import com.moneymanager.global.enums.ErrorCode;
import com.moneymanager.global.exception.ApplicationException;
import com.moneymanager.member.domain.dto.request.MemberCreateRequest;
import com.moneymanager.member.domain.dto.response.EmailAvailabilityResponse;
import com.moneymanager.member.domain.dto.response.UsernameAvailabilityResponse;
import com.moneymanager.member.domain.vo.MemberNumber;
import com.moneymanager.member.entity.Member;
import com.moneymanager.member.entity.MemberDetail;
import com.moneymanager.member.enums.Gender;
import com.moneymanager.member.repository.MemberDetailRepository;
import com.moneymanager.member.repository.MemberRepository;
import com.moneymanager.member.service.email.redis.EmailVerificationRedisService;
import com.moneymanager.member.service.validation.MemberDuplicateValidator;
import com.moneymanager.member.service.validation.MemberFieldValidator;
import com.moneymanager.member.service.validation.MemberRegistrationValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.moneymanager.global.enums.ErrorCode.REQUIRED_NOT_EXIST;


/**
 * <p>
 * 패키지이름    : com.moneymanager.member.service.application<br>
 * 파일이름       : MemberInfoService<br>
 * 작성자          : areum Jang<br>
 * 생성날짜       : 2026-10-30<br>
 * 역할             : 회원 정보 조회, 중복 검증 등 조회와 관련된 흐름을 관리하는 오케스트라 클래스
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberInfoService {

    private final EmailVerificationRedisService verificationRedisService;

    private final MemberFieldValidator fieldValidator;
    private final MemberDuplicateValidator duplicateValidator;
    private final MemberRegistrationValidator registrationValidator;

    private final PasswordEncoder passwordEncoder;
    private final MemberRepository memberRepository;
    private final MemberDetailRepository memberDetailRepository;

    @WorkLog("아이디 중복 확인")
    public UsernameAvailabilityResponse processUsernameVerification(String username) {
        fieldValidator.validateUsername(username);

        boolean isExist = duplicateValidator.existsUsername(username);

        return new UsernameAvailabilityResponse(!isExist);
    }

    @WorkLog("이메일 중복 확인")
    public EmailAvailabilityResponse processEmailVerification(String email) {
        fieldValidator.validateEmail(email);

        boolean isExist = duplicateValidator.existsEmail(email);

        return new EmailAvailabilityResponse(!isExist);
    }

    @WorkLog("회원가입")
    @Transactional
    public void register(MemberCreateRequest request) {
        //요청값 검증
        registrationValidator.validateSignup(request);

        //이메일 인증완료 확인
        boolean existsToken = verificationRedisService.existsVerificationToken(request.email());
        if(!existsToken) {
            throw new ApplicationException(
                    REQUIRED_NOT_EXIST,
                    "error.signup.failed"
            );
        }

        //비밀번호 암호화
        String encodePassword = passwordEncoder.encode(request.password());

        //회원 생성
        String id = UlidCreator.getUlid().toString();

        Member member =  Member.create(id, MemberNumber.generate(), request.username(), encodePassword, request.name(), request.birth(), request.email());
        MemberDetail detail = MemberDetail.create(id, Gender.from(request.gender()));

        //회원저장
        saveMember(member, detail);

        //인증토큰 삭제
        verificationRedisService.deleteVerificationToken(request.email());
    }

    private void saveMember(Member member, MemberDetail memberDetail) {
        try{
            memberRepository.insert(member);
            memberDetailRepository.insert(memberDetail);
        }catch (DuplicateKeyException e){
            log.warn("회원 저장 실패 - id={}, reason=DB 제약조건 위반", member.getId(), e);

            throw new ApplicationException(
                    ErrorCode.CONSTRAINT_VIOLATION,
                    "error.signup.failed",
                    e
            );
        }
    }

}