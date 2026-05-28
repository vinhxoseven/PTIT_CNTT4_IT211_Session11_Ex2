# Phân tích logic: Lỗi trong phương thức updateStock

## Có 2 lỗi logic trong mã nguồn

### Lỗi 1: Quên gọi productRepository.save(product)

Sau khi cập nhật stockQuantity bằng product.setStockQuantity(newStock),
code không gọi productRepository.save(product) để lưu xuống database.
Kết quả: giá trị chỉ thay đổi trong bộ nhớ, DB vẫn giữ số cũ.
Đây là nguyên nhân chính gây sai lệch tồn kho.

### Lỗi 2: Sử dụng sai loại Exception

Code ném IllegalStateException khi tồn kho âm, nhưng đây là lỗi do
input không hợp lệ (người dùng yêu cầu trừ quá nhiều), nên dùng
IllegalArgumentException phù hợp hơn theo quy tắc nghiệp vụ.
