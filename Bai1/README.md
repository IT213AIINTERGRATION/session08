# BÀI 1: XÂY DỰNG ETL PIPELINE NẠP TÀI LIỆU CRM VÀO SUPABASE PGVECTOR

## 📌 Khung Phân Tích Kỹ Thuật

### 1. Tại sao `maximum-pool-size` cần giới hạn tối đa = 4 trên Supabase Free Tier?
- **Giới hạn Connection của Supabase Free Tier**: Gói miễn phí của Supabase chỉ cấp tối đa 60 kết nối đồng thời trên toàn bộ dự án (shared across DB, API, and Direct Pooler).
- **Tránh kiệt quệ tài nguyên (Connection Exhaustion)**: Nếu ứng dụng Spring Boot khởi tạo HikariCP pool quá lớn (ví dụ default 10 connections per instance), khi deploy nhiều replica hoặc chạy đồng thời với các tác vụ Ingestion khác sẽ nhanh chóng vượt quá quota Supabase ➔ Dẫn đến lỗi `FATAL: remaining connection slots are reserved for non-replication superuser connections`.
- **Tối ưu hóa với Pooler**: Việc đặt `maximum-pool-size: 4` kết hợp Supabase Transaction Pooler (Port 6543) đảm bảo ứng dụng giữ ít connection mở nhất nhưng vẫn đạt hiệu năng giao dịch cao.

---

### 2. Phân tích ảnh hưởng của tham số `minChunkSizeChars = 120` đến chất lượng truy vấn RAG
- **Loại bỏ Chunk nhiễu (Noise Filtering)**: Khi chia nhỏ tài liệu Markdown, các tiêu đề ngắn (ví dụ `# Điều 1`), khoảng trắng, hoặc các đường kẻ ngang `---` thường tạo ra các chunk chỉ dài 10-30 ký tự. Các chunk này không mang giá trị ngữ nghĩa nhưng vẫn bị nhúng vector.
- **Tránh pha loãng chỉ số Cosine Similarity**: Nếu nhúng các chunk ngắn rác, khi truy vấn tìm kiếm Top K, các chunk này có thể bị xếp hạng cao bất ngờ (false positive) do thiếu từ ngữ đối sánh.
- **`minChunkSizeChars = 120`** ép buộc bỏ qua tất cả các đoạn dưới 120 ký tự, đảm bảo mọi chunk lưu vào Supabase pgvector đều có nội dung nghiệp vụ hoàn chỉnh.
