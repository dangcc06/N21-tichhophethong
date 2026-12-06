# Mở ứng dụng demo

## Chuẩn bị

Cài Git và Docker Desktop, sau đó mở Docker Desktop.
Trên Windows, Docker Desktop cần chạy Linux containers.

## Khởi động

Mở terminal tại thư mục dự án có tệp `docker-compose.yml`, rồi chạy:

```bash
git switch feat/ui-ux
docker compose up --build -d
docker compose ps
```

Lần đầu cần mạng để tải các image và thư viện. Chờ cả 5 dịch vụ hiện
`healthy`, sau đó mở **http://localhost:8080/** trên trình duyệt.

## Tra cứu thử

| Mã sinh viên | Kết quả |
| --- | --- |
| SV001 | Còn nợ 5.000.000 ₫, đã nộp một phần |
| SV002 | Còn nợ 0 ₫, đã nộp đủ |
| SV003 | Còn nợ 20.000.000 ₫, chưa nộp |
| SV999 | Không tìm thấy dữ liệu |
| bad.id | Thông báo mã sai định dạng |

Nhập mã rồi bấm **Tra cứu** hoặc chọn mã mẫu.
Mở **Xem phản hồi API** để xem dữ liệu JSON và mã truy vết.
Nhãn **200 OK** là mã phản hồi HTTP, còn **ms** là thời gian phản hồi Portal.

## Dừng và xử lý lỗi

Dừng ứng dụng, giữ dữ liệu:

```bash
docker compose down
```

Nếu chưa mở được trang hoặc dịch vụ chưa `healthy`, xem nhật ký:

```bash
docker compose logs --tail=100 portal academic-service finance-service
```

Nếu cổng bị chiếm, tạo tệp `.env` từ `.env.example`, sửa
`PORTAL_HOST_PORT`, `ACADEMIC_HOST_PORT` hoặc `FINANCE_HOST_PORT`, rồi chạy lại
`docker compose up --build -d`. Nếu đổi cổng Portal thành 8090, mở
**http://localhost:8090/**.
