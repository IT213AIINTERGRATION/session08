# BÀI 2: CHIẾN LƯỢC CHUNKING TỐI ƯU CHO TÀI LIỆU CRM

## 📌 Khung Phân Tích & So Sánh Chiến Lược

### 1. Bảng so sánh 2 chiến lược Phân mảnh Văn bản (Chunking Strategy)

| Tiêu chí | Token-based Chunking (`TokenTextSplitter`) | Header-based Chunking (`MarkdownHeaderSplitter`) |
| :--- | :--- | :--- |
| **Nguyên lý hoạt động** | Cắt văn bản dựa trên cố định số lượng Token (từ/tiếng) kèm tham số Overlap gối đầu. | Cắt văn bản dựa trên các thẻ tiêu đề Markdown (`#`, `##`, `###`). |
| **Phù hợp nhất với** | **Tài liệu Loại A** (Quy trình Step-by-step liên tục). | **Tài liệu Loại B** (Chính sách phân cấp rõ ràng theo mục). |
| **Ưu điểm** | Đảm bảo kích thước mỗi chunk đồng đều, vừa vặn với context window của LLM. | Giữ nguyên cấu trúc logic của từng tiêu đề mục, không bao giờ cắt ngang một câu điều khoản. |
| **Nhược điểm** | Có thể ngắt dòng giữa các tiêu đề nếu không cấu hình Overlap hợp lý. | Kích thước chunk phụ thuộc độ dài đoạn văn bản dưới mỗi tiêu đề (có thể quá ngắn hoặc quá dài). |

---

### 2. Phân tích cơ chế duy trì ngữ cảnh (`minChunkSizeChars`)
- Khi xử lý tài liệu Loại A (Quy trình hoàn tiền 4 bước), nếu bước 1 dài 50 từ và bước 2 dài 30 từ, việc ngắt lung tung sẽ làm mất thứ tự logic.
- Tham số `minChunkSizeChars = 150` buộc thuật toán phân mảnh gom đủ dung lượng chữ tối thiểu trước khi xuất chunk, ngăn chặn tình trạng tạo ra các chunk chỉ chứa 1 bước đơn lẻ thiếu bối cảnh tiền đề.

---

### 3. Mã nguồn Cấu hình Spring Beans

```java
@Configuration
public class ChunkingConfig {

    @Bean
    @Primary
    public TokenTextSplitter tokenTextSplitterTypeA() {
        return new TokenTextSplitter(600, 150, 10, 10000, true);
    }

    @Bean(name = "tokenTextSplitterTypeB")
    public TokenTextSplitter tokenTextSplitterTypeB() {
        return new TokenTextSplitter(400, 80, 5, 10000, true);
    }
}
```
