# BÀI 3: TỐI ƯU TRUY VẤN RAG PHÒNG THỦ & TRÁNH ẢO TƯỞNG

## 📌 Khung Phân Tích Kỹ Thuật

### 1. Bảng so sánh 3 công thức đo khoảng cách vector trong pgvector

| Phép đo Distance Metric | Công thức toán học trong pgvector | Đặc điểm & Phù hợp nhất | Lý do lựa chọn cho RAG |
| :--- | :--- | :--- | :--- |
| **Cosine Similarity** (`vector_cosine_ops`) | $1 - \frac{A \cdot B}{\|A\| \|B\|}$ | Đo góc giữa 2 vector, **không phụ thuộc vào độ dài/độ chuẩn hóa (magnitude)** của văn bản. | **TỐI ƯU NHẤT CHO RAG**: Đo chính xác độ tương đồng ngữ nghĩa bất kể câu hỏi ngắn hay văn bản dài. |
| **L2 Distance / Euclidean** (`vector_l2_ops`) | $\|A - B\|_2 = \sqrt{\sum (A_i - B_i)^2}$ | Đo khoảng cách hình học tuyệt đối giữa 2 điểm trong không gian N chiều. | Nhạy cảm với độ dài văn bản, nếu vector chưa normalize có thể gây méo kết quả. |
| **Dot Product / Inner Product** (`vector_ip_ops`) | $- (A \cdot B)$ | Tích vô hướng giữa 2 vector. Tính toán nhanh nhất về mặt CPU. | Chỉ chính xác khi toàn bộ vector trong DB và query đã được chuẩn hóa L2 (Unit length = 1). |

---

### 2. Phân tích nguyên lý Truy vấn RAG Phòng thủ (Defensive RAG)
- **Thiết lập SimilarityThreshold = 0.75 & Top K = 3**:
  Khi người dùng nhập câu hỏi ngoài phạm vi nghiệp vụ (Out-of-domain query như *"Hôm nay thời tiết thế nào?"*), kết quả Cosine Similarity trả về từ PGVector thường sẽ `< 0.50`.
- **Cơ chế Ngắt mạch (Short-circuiting)**:
  `RAGRetrievalService` lập tức kiểm tra danh sách kết quả lọc qua ngưỡng `0.75`. Nếu danh sách rỗng ➔ Trả về trực tiếp thông báo chuẩn *"Xin lỗi, thông tin bạn tìm kiếm không nằm trong tài liệu quy chế của chúng tôi."* mà **KHÔNG GỌI SANG OPENAI API**.
- **Lợi ích**:
  - Tiết kiệm 100% chi phí API Token cho các câu hỏi rác.
  - Ngăn chặn hoàn toàn rủi ro LLM tự ảo tưởng (Hallucination) câu trả lời không có trong tài liệu.
