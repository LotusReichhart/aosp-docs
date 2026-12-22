# 04 · ART, Zygote và system service

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 8](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=8) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=5)

[ART](../tu-dien/README.md#art) (Android Runtime) chạy mã [DEX](../tu-dien/README.md#dex) (Dalvik Executable) trong ứng dụng. ART có thể thông dịch từng lệnh, dùng [JIT](../tu-dien/README.md#jit) (Just-In-Time) để biên dịch khi ứng dụng đang chạy hoặc dùng [AOT](../tu-dien/README.md#aot) (Ahead-Of-Time) để biên dịch trước khi chạy.

[Zygote](../tu-dien/README.md#zygote) là process mẹ. Nó [preload](../tu-dien/README.md#preload) một số lớp và tài nguyên rồi gọi [fork](../tu-dien/README.md#fork) để tạo process con. Cơ chế [copy-on-write](../tu-dien/README.md#copy-on-write) cho phép chia sẻ các trang nhớ cho đến khi cần bản riêng để ghi.

- [system_server](../tu-dien/README.md#system_server) là process chứa nhiều [system service](../tu-dien/README.md#system-service), ví dụ [Package Manager](../tu-dien/README.md#package-manager) quản lý các gói ứng dụng.
- [Service](../tu-dien/README.md#service) là thành phần ứng dụng khai báo trong [AndroidManifest.xml](../tu-dien/README.md#androidmanifestxml). [framework](../tu-dien/README.md#framework) quản lý [lifecycle](../tu-dien/README.md#lifecycle) của nó.
- Một [daemon](../tu-dien/README.md#daemon) là chương trình chạy nền. Chương trình [native](../tu-dien/README.md#native) được biên dịch cho kiến trúc [CPU](../tu-dien/README.md#cpu) (Central Processing Unit) đích và có thể do [init](../tu-dien/README.md#init), process đầu tiên của Android, quản lý.

Thử lần theo [getPackageInfo](../tu-dien/README.md#getpackageinfo), hàm hỏi thông tin gói. Lớp [ApplicationPackageManager](../tu-dien/README.md#applicationpackagemanager) phía ứng dụng có thể trả kết quả ngay từ [cache](../tu-dien/README.md#cache). Khi cần [IPC](../tu-dien/README.md#ipc) (Inter-Process Communication), giao diện [IPackageManager](../tu-dien/README.md#ipackagemanager) dùng [Binder](../tu-dien/README.md#binder), cơ chế chuyển lời gọi giữa process. [server](../tu-dien/README.md#server) tra [snapshot](../tu-dien/README.md#snapshot) và kiểm tra quyền [caller](../tu-dien/README.md#caller).

Trong hình, [Activity](../tu-dien/README.md#activity) là thành phần giao diện. Manager là [client](../tu-dien/README.md#client) giúp ứng dụng gọi [API](../tu-dien/README.md#api) (Application Programming Interface) của một dịch vụ.

[![Zygote tạo ra những process nào?](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Zygote tạo ra những process nào?*

## Thực hành trên mã nguồn

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
core=frameworks/base/core/java/android
pm=frameworks/base/services/core/java/com/android/server/pm
rg -n 'getPackageInfoAsUserCached' "$core/app/ApplicationPackageManager.java"
rg -n 'getPackageInfoAsUserCached|ActivityThread.getPackageManager\(\).getPackageInfo' "$core/content/pm/PackageManager.java"
rg -n 'getPackageInfo\(' "$core/content/pm/IPackageManager.aidl" "$pm/IPackageManagerBase.java"
rg -n 'getPackageInfoInternal|filterAppAccess' "$pm/ComputerEngine.java" | head
```

**Đọc kết quả.** Vẽ hai nhánh cache hit khi đã có kết quả trong cache và cache miss khi cần hỏi dịch vụ. Ghi tên gói (`packageName`), cờ tùy chọn (`flags`) và mã người dùng (`userId`) trên mũi tên IPC. User được hỏi về có thể khác user của process gọi, nên server vẫn phải xét quyền.

[![getPackageInfo khi cache không có dữ liệu](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · getPackageInfo khi cache không có dữ liệu*

Thử bỏ qua hai mũi tên giữa. Trường hợp nào cho phép trả kết quả mà không cần IPC?

## Khi có VM

[pidof](../tu-dien/README.md#pidof) tìm PID. `service check package` kiểm tra dịch vụ quản lý gói. [dumpsys](../tu-dien/README.md#dumpsys) in trạng thái chẩn đoán.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell pidof system_server
adb shell service check package
adb shell dumpsys package com.android.car.settings | head -40
```

**Tự kiểm.** Vì sao dumpsys thấy package mà ứng dụng nhận [NameNotFoundException](../tu-dien/README.md#namenotfoundexception) (không tìm thấy tên)? Kiểm tra người dùng, cờ truy vấn và [package visibility](../tu-dien/README.md#package-visibility). [shell](../tu-dien/README.md#shell) và ứng dụng có danh tính khác nhau. Dữ liệu dumpsys không chứng minh lệnh gọi cụ thể đã đi qua Binder.

---

**Mở mã nguồn** · [ApplicationPackageManager.java](../../frameworks/base/core/java/android/app/ApplicationPackageManager.java) · [IPackageManagerBase.java](../../frameworks/base/services/core/java/com/android/server/pm/IPackageManagerBase.java)

[← Process, thread và bộ nhớ](../03-process-thread-memory/README.md) · [Mục lục](../README.md) · [Từ reset đến Launcher →](../05-boot/README.md)
