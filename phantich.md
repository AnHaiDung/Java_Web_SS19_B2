1. Lỗ hổng Hardcode khóa bí mật (HARDCODED_SECRET_KEY)
Vấn đề: Chuỗi mật mã để ký JWT bị viết chết (hardcode) ngay trong mã nguồn và quá ngắn.
Kịch bản & Hậu quả: Kẻ xấu có thể lấy được khóa này thông qua việc đọc mã nguồn (Git rò rỉ, dịch ngược file .class). Khi có khóa, kẻ xấu tự tạo ra một token giả mạo quyền admin mà không cần đăng nhập, từ đó tùy ý đặt lệnh giao dịch trái phép hoặc đánh cắp tài sản.

2. Lỗ hổng Thời gian sống quá dài (ACCESS_TOKEN_EXPIRATION_DAYS = 30)
Vấn đề: Access Token có hiệu lực liên tục trong suốt 30 ngày.
Kịch bản & Hậu quả: Do Access Token là dạng Stateless (hệ thống không kiểm tra database mỗi lần xác thực), nếu người dùng vô tình bị lộ token (ví dụ: dùng Wi-Fi công cộng bị hack), kẻ tấn công có thể dùng token trộm được đó để truy cập tài khoản liên tục trong 30 ngày mà không cách nào ngăn chặn ngay lập tức.