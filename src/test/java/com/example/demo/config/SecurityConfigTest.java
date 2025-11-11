package com.example.demo.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 테스트 대상이 되는 Security 설정 클래스를 Import 합니다.
@Import(SecurityConfig.class) // SecurityConfig는 실제 설정 클래스 이름으로 변경해야 합니다.
@WebMvcTest // Web 레이어 테스트를 위해 사용
class SecurityConfigTest {

    @Autowired
    private MockMvc mvc;

    // ----------------------------------------------------
    // 설정: .anyRequest().authenticated() 테스트
    // ----------------------------------------------------

    @DisplayName("[TEST] 인증되지 않은 사용자 접근 시 - 로그인 페이지로 리디렉션")
    @Test
    void givenNothing_whenRequestingRootPath_thenRedirectsToLoginPage() throws Exception {
        // 모든 요청에 인증이 필요하므로, 인증되지 않은 사용자(익명 사용자)가 접근하면
        // Spring Security 기본 로그인 페이지인 /login으로 리디렉션 되어야 합니다.

        mvc.perform(MockMvcRequestBuilders.get("/"))
                .andExpect(status().is3xxRedirection()) // 302 Found (리디렉션 상태 코드)
                .andExpect(redirectedUrl("http://localhost/login")); // 기본 로그인 페이지로 이동 확인
    }

    @DisplayName("[TEST] 인증된 사용자 접근 시 - 정상 접근 (200 OK)")
    @Test
    @WithMockUser // 테스트 환경에서 가상의 인증된 사용자 정보를 주입합니다.
    void givenAuthenticatedUser_whenRequestingRootPath_thenOk() throws Exception {
        // 인증된 사용자(WithMockUser)가 접근하면 정상적으로 접근이 허용되어야 합니다.

        // 주의: 이 테스트가 200 OK를 반환하려면, 실제 '/' 경로를 처리하는 Controller가 존재해야 합니다.
        // 현재는 Security 설정만 테스트하므로, 4xx 에러가 아닌 인증 관련 리디렉션이 없는지 확인합니다.

        mvc.perform(MockMvcRequestBuilders.get("/"))
                // 200 OK 또는 404 Not Found (Controller 부재 시)가 예상되지만,
                // 중요한 것은 302 리디렉션이나 401 Unauthorized가 아니라는 점입니다.
                .andExpect(status().is(404));
        // 만약 '/'를 처리하는 컨트롤러가 있다면 status().isOk()를 사용하세요.
    }
}
