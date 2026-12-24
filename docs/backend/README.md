# Backend — đã chuyển repo

Tài liệu backend (thiết kế, API, deploy, nhật ký dựng VPS, task) đã chuyển sang repo **[`KhangTranMinh/pokepoke-backend`](https://github.com/KhangTranMinh/pokepoke-backend)**, thư mục `docs/` (từ 2026-12-08). Chỉ sửa ở đó; bản cũ trong repo này đã xóa để không bị lệch.

Dành cho app Android:

| Cần | Ở repo backend |
|---|---|
| Hợp đồng REST API, mã lỗi | `docs/api.md` |
| Gợi ý task tích hợp Android Phase 1 | `docs/api.md` §9 |
| Phiên bản app tối thiểu (`GET v1/app-config`, header `X-App-Platform` / `X-App-Version`, `426 update_required`) | `docs/api.md` §12; phía app: contracts.md §12c |
| Base URL theo môi trường | `docs/README.md` §Môi trường: dev `https://dev.pokepoke-khang.duckdns.org/`, qa và stg `https://qa.pokepoke-khang.duckdns.org/`, prod `https://pokepoke-khang.duckdns.org/` |
| Cấu hình Google Sign-In (Web / Android client ID) | `docs/deploy.md` §6 |

Lịch sử bản thiết kế khi còn ở đây: PR #45 của repo này.
