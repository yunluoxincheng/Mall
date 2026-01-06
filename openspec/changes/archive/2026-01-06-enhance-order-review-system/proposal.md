# Change: 完善订单评价系统

## Why
当前系统虽然后端已实现评论API，前端商品详情页也有评论展示，但用户无法从订单页面直接评价已完成的订单。用户在订单页面点击"评价"按钮时，只显示一个未实现的消息提示。需要完善订单到评价的完整流程，让用户能够方便地对已完成的订单进行评价。

## What Changes
- 在订单页面添加评价弹窗，允许用户直接对订单商品进行评价和打分
- 评价提交后，评论能在商品详情页正常显示
- 优化商品详情页的评价提交限制，提示用户从订单页评价
- 确保评论API与订单状态的关联正确（只有已完成的订单可以评价）

## Impact
- Affected specs:
  - `comments` - 修改评论提交的场景，增加订单页面评价入口
- Affected code:
  - `mall-frontend/src/pages/Orders.vue` - 实现评价弹窗功能
  - `mall-frontend/src/pages/ProductDetail.vue` - 优化评价提示
  - 后端API已实现，无需修改
