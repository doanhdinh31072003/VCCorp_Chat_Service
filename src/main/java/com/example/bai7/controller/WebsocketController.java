package com.example.bai7.controller;
/*
sau khi login -> truy cap vao ws thay doi trang thai dang onl
khi nguoi dung offline can gui message vao hang doi queue trong db
tại vì nếu người dùng thoát phiên sử dung ws thì thông tin tin nhắn nhận đc đếm ng dung
se không đươcj lưu lại bởi ws quản lý giống như broker kafa khi kết nối lại tự dộng nhận tin
nhắn cũ
cần lấy thông tin trong hàng đợi với các tin nhắn chưa đọc
còn nếu 2 ng dùng đang onl mà gửi tin nhắn đến nhau thì chắc chắn sẽ nhận đc tin nhắn r
 Trả lại ngay danh sách message trong hàng chờ của user request lên, nếu
user đó có ít nhất 1 message trong hàng chờ.
§ Đợi tối đa 10s, nếu không có message mới thì sẽ resp lại một danh sách
rỗng
 */

public class WebsocketController {

}
