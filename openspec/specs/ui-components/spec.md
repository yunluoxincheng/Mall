# ui-components Specification

## Purpose
TBD - created by archiving change fix-homepage-video-banner-sizing. Update Purpose after archive.
## Requirements
### Requirement: 视频轮播模块尺寸适配
首页视频轮播模块 SHALL 正确适配不同宽高比的视频内容，确保视频完整显示且保持原始宽高比。

#### Scenario: 视频完整显示
- **WHEN** 视频轮播模块显示任何宽高比的视频
- **THEN** 视频应当完整显示，不裁切视频内容
- **AND** 视频应保持原始宽高比
- **AND** 视频应在轮播容器内居中显示

#### Scenario: 轮播容器高度保持
- **WHEN** 视频轮播模块显示视频
- **THEN** 轮播容器高度应保持 400px 不变
- **AND** 视频应适配该高度限制

#### Scenario: 桌面端视频播放
- **WHEN** 用户在桌面端（宽度 > 1024px）访问首页
- **THEN** 视频应自动播放（静音）
- **AND** 视频播放完成后自动切换到下一项

#### Scenario: 移动端占位符显示
- **WHEN** 用户在移动端（宽度 <= 1024px）访问首页
- **THEN** 应显示视频占位符而非视频本身
- **AND** 占位符应显示视频标题或相关文本

