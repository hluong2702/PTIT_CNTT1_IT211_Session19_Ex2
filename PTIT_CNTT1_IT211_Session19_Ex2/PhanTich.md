Trong hệ thống giao dịch chứng khoán, tính toàn vẹn và xác thực là yếu tố sống còn. Đoạn mã InsecureTokenService ban đầu chứa hai "tử huyệt" bảo mật:

1. Lỗ hổng Hardcoded Secret Key
   Vấn đề: Khóa bí mật (HARDCODED_SECRET_KEY) được ghi trực tiếp dưới dạng văn bản thuần túy trong mã nguồn.

Kịch bản khai thác: Kẻ tấn công có thể lấy được khóa này thông qua việc dịch ngược (reverse-engineering) file .class, truy cập vào kho chứa mã nguồn (GitHub/GitLab) nếu bị lộ, hoặc quét bộ nhớ (memory dump).

Hậu quả: Khi có khóa này, kẻ tấn công đóng vai trò là "người tạo ra luật chơi". Họ có thể tự ký các Token mới với quyền admin hoặc mạo danh bất kỳ tài khoản đại gia nào để thực hiện lệnh mua/bán, chuyển tiền bất hợp pháp. Hệ thống hoàn toàn tin tưởng các Token này vì chữ ký số khớp với khóa bị lộ.

2. Lỗ hổng Expiration Time quá dài (30 ngày)
   Vấn đề: ACCESS_TOKEN_EXPIRATION_DAYS = 30 là một khoảng thời gian quá lớn cho một token mang tính quyền lực cao.

Kịch bản khai thác: Nếu người dùng vô tình để lộ Access Token (qua tấn công XSS, log máy chủ, hoặc bị đánh cắp máy tính), kẻ tấn công có tới 30 ngày để hoành hành.

Hậu quả: Ngay cả khi người dùng đổi mật khẩu, Access Token cũ vẫn có hiệu lực cho đến khi hết hạn. Trong lĩnh vực chứng khoán, 30 ngày là quá đủ để một tài khoản bị vét sạch tài sản.