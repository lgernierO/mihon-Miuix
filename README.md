# Mihon Miuix OS4

基于 [Mihon](https://github.com/mihonapp/mihon) 的 Miuix 界面分支，使用 [Miuix 0.9.5-rc02](https://github.com/compose-miuix-ui/miuix/releases/tag/v0.9.5-rc02) 的 OS4 Glass 组件。

[![Build](https://img.shields.io/github/actions/workflow/status/lgernierO/mihon-Miuix/build.yml?branch=main&label=Build)](https://github.com/lgernierO/mihon-Miuix/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/lgernierO/mihon-Miuix)](https://github.com/lgernierO/mihon-Miuix/releases/latest)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue)](./LICENSE)

## 更新内容

- 将 Miuix 从 0.9.4 升级至 0.9.5-rc02，顶部栏、底部导航、标签栏、对话框、底部弹层及菜单采用 OS4 Glass 组件。
- 筛选标签支持横向滚动，书架分类与分页栏随翻页定位到选中项；常规底部弹层使用固定表头，开源许可详情保留滚动渐进模糊。
- 更新阅读器工具栏、图标、阅读模式和页面操作面板，新增章节目录弹窗，支持定位当前章节、排序、书签标识及章节隐藏管理。
- 修复 WebGPU 惯性滚动期间显式跳章后，旧动画继续影响新章节的问题。
- 追踪日期改用滚轮选择，并根据开始日期、完成日期和当前日期限制可选范围。
- 更新 Gradle 9.9.2、Android Gradle Plugin 9.5.3 及云端 SDK 安装配置，构建和发布保留格式与数据库迁移检查。

## 下载

从[本仓库 Releases](https://github.com/lgernierO/mihon-Miuix/releases/latest) 下载 APK。支持 Android 8.0 及以上版本，提供通用版和 arm64-v8a、armeabi-v7a、x86、x86_64 架构版本。

## 上游与许可

本项目保留 Mihon 的本地阅读、阅读器配置、书架分类、追踪、更新与备份功能。上游文档见 [Mihon](https://mihon.app/docs/)。

应用不提供或托管漫画内容，与可用的内容提供方没有隶属关系。

Copyright © 2015 Javier Tomás
Copyright © 2024 Mihon Open Source Project

本项目采用 [Apache License 2.0](./LICENSE)，感谢 [Mihon 贡献者](https://github.com/mihonapp/mihon/graphs/contributors)与 [Miuix](https://github.com/compose-miuix-ui/miuix) 项目。
