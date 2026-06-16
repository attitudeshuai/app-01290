package com.notebook.config;

import com.notebook.security.CustomAccessDeniedHandler;
import com.notebook.security.CustomAuthenticationEntryPoint;
import com.notebook.security.CustomUserDetailsService;
import com.notebook.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security配置类
 * 配置JWT认证、权限控制和异常处理
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private CustomAuthenticationEntryPoint authenticationEntryPoint;

    @Autowired
    private CustomAccessDeniedHandler accessDeniedHandler;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // 禁用CSRF（使用JWT不需要CSRF保护）
            .csrf().disable()
            
            // 配置会话管理为无状态
            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            
            // 配置URL访问权限
            .authorizeRequests()
                // 公开接口：登录、注册
                // 注意：由于application.yml配置了context-path: /api
                // Controller的@RequestMapping("/auth")实际路径是/api/auth
                // 但在SecurityConfig中只需要配置/auth（不带/api前缀）
                .antMatchers("/auth/login", "/auth/register").permitAll()
                
                // 公开接口：通用接口
                .antMatchers("/common/**").permitAll()
                
                // 管理员接口：只有ADMIN角色可以访问
                .antMatchers("/admin/**").hasRole("ADMIN")
                
                // 督导接口：ADMIN和SUPERVISOR角色可以访问
                .antMatchers("/supervisor/**").hasAnyRole("ADMIN", "SUPERVISOR")
                
                // 教师接口：ADMIN、SUPERVISOR和TEACHER角色可以访问
                .antMatchers("/teacher/**").hasAnyRole("ADMIN", "SUPERVISOR", "TEACHER")
                
                // 学生接口：所有认证用户都可以访问
                .antMatchers("/student/**").hasAnyRole("ADMIN", "SUPERVISOR", "TEACHER", "STUDENT")
                
                // 其他所有请求都需要认证
                .anyRequest().authenticated()
            .and()
            
            // 配置异常处理
            .exceptionHandling()
                .authenticationEntryPoint(authenticationEntryPoint)  // 401处理
                .accessDeniedHandler(accessDeniedHandler)            // 403处理
            .and()
            
            // 添加JWT过滤器（在UsernamePasswordAuthenticationFilter之前）
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        // 配置UserDetailsService和密码编码器
        auth.userDetailsService(userDetailsService)
            .passwordEncoder(passwordEncoder());
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // 使用NoOpPasswordEncoder因为密码验证在AuthService中使用自定义逻辑（SHA-256 + salt）
        // Spring Security只需要匹配已经加密的密码
        return NoOpPasswordEncoder.getInstance();
    }
}
