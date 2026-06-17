# Vận dụng cơ bản 2 - Bảo mật API

## Phần 1 - Phân tích logic

Trong ứng dụng web truyền thống, người dùng thường đăng nhập bằng form và server lưu trạng thái đăng nhập trong session. Trình duyệt tự động gửi cookie session trong các request sau đó. Vì cookie được gửi tự động, một website độc hại có thể lừa trình duyệt của người dùng đã đăng nhập gửi request `POST`, `PUT` hoặc `DELETE` tới hệ thống. CSRF token được dùng để chứng minh request thật sự xuất phát từ trang hợp lệ của ứng dụng, không phải từ một site khác.

Trong REST API stateless/token-based, client như mobile app thường gửi access token chủ động trong header `Authorization: Bearer ...`. Server không dựa vào session cookie để nhận diện người dùng. Vì site bên thứ ba không thể tự động gắn header token này vào request của nạn nhân, nguy cơ CSRF thấp hơn nhiều so với mô hình session-cookie truyền thống. Do đó, với các API chỉ xác thực bằng token trong header và không dùng cookie session, có thể bỏ qua CSRF cho nhóm endpoint API.

Tuy vậy, không nên vô hiệu hóa CSRF một cách mù quáng cho toàn bộ ứng dụng. Nếu ứng dụng vẫn có trang web truyền thống, form quản trị, hoặc bất kỳ luồng xác thực nào dựa trên cookie/session, việc tắt CSRF toàn cục sẽ mở ra lỗ hổng cho kẻ tấn công ép trình duyệt người dùng đã đăng nhập thực hiện thao tác nhạy cảm như đổi mật khẩu, cập nhật thông tin hoặc xóa dữ liệu.

## Phần 2 - Thực thi

Cấu hình đã được thêm tại `src/main/java/com/example/globalconnect_security/config/SecurityConfig.java`.

Các điểm chính:

- Cho phép public `/api/auth/register` và `/api/auth/login`.
- Bắt buộc xác thực với các endpoint còn lại trong `/api/**`.
- Cấu hình session stateless cho REST API.
- Tắt form login và HTTP Basic mặc định để tránh redirect/trang login không phù hợp với mobile API.
- Bỏ qua CSRF cho `/api/**`, nhưng vẫn giữ CSRF cho các route ngoài API nếu sau này ứng dụng có thêm web form truyền thống.
- Trả `401 Unauthorized` cho request API chưa xác thực thay vì redirect.

```java
@Bean
public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
    return http
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .exceptionHandling(exception -> exception
                    .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(authorize -> authorize
                    .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                    .requestMatchers("/api/**").authenticated()
                    .anyRequest().permitAll())
            .build();
}
```
