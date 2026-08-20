# BÀI 4: TRIỂN KHAI API CONTROLLER TÍCH HỢP QUESTIONANSWERADVISOR

## 📌 Thiết Kế Kiến Trúc REST API

### 1. Luồng hoạt động tự động của `QuestionAnswerAdvisor`
```
Client (POST /api/v1/crm/chat)
      │
      ▼
CrmChatController
      │
      ├──> QuestionAnswerAdvisor Interceptor
      │         │
      │         ├──> 1. Trích xuất câu hỏi 'query' từ User Prompt
      │         ├──> 2. Gọi VectorStore.similaritySearch(searchRequest)
      │         └──> 3. Tự động chèn văn bản Context vào System Prompt
      │
      ▼
ChatClient (Gửi Prompt hoàn chỉnh bao gồm Context & Constraints sang LLM)
      │
      ▼
Response JSON trả về Client
```

---

### 2. Định dạng Endpoint API & Curl minh họa

- **Endpoint**: `POST /api/v1/crm/chat`
- **Headers**: `Content-Type: application/json`
- **Request Body**:
```json
{
  "query": "Quy trình đổi mới sản phẩm sọc màn hình trong 7 ngày được quy định như thế nào?"
}
```

- **Response Body**:
```json
{
  "status": "SUCCESS",
  "query": "Quy trình đổi mới sản phẩm sọc màn hình trong 7 ngày được quy định như thế nào?",
  "answer": "Dựa trên quy chế CRM: Sản phẩm vỡ sọc màn hình do lỗi nhà sản xuất mua trong 7 ngày đầu tiên được hỗ trợ đổi mới 100%."
}
```
