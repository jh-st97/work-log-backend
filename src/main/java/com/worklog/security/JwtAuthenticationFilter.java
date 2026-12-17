package com.worklog.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
	
	private final JwtTokenProvider jwtTokenProvider;
	
	
	public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider) {
		this.jwtTokenProvider = jwtTokenProvider;
	}
	
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		
		String token = resolveToken(request);														// 1. 요청에서 출입증 꺼냄
		
		if (token != null && jwtTokenProvider.isValid(token)) {										// 2. 출입증이 있고 진짜인가?
			Long memberId = jwtTokenProvider.getMemberId(token);									// 3. 출입증에서 '누구'인지 꺼냄

			UsernamePasswordAuthenticationToken authentication =
					new UsernamePasswordAuthenticationToken(memberId, null, java.util.List.of());
			SecurityContextHolder.getContext().setAuthentication(authentication);					// 4. 이 요청은 memberId번 회원이 한 것 이라고 기록
		}
		
		filterChain.doFilter(request, response);													// 5. 통과시켜서 다음(컨트롤러)로 보냄
		
	}


	private String resolveToken(HttpServletRequest request) {										
		String header = request.getHeader("Authorization");
		
		if (header != null && header.startsWith("Bearer ")) {
			return header.substring(7);
		}
		
		return null;
	}

}
