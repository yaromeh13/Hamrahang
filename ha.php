<?php
define('HA_BOOT', 1);    
include_once __DIR__ . '/head_inc.php';//session_destroy();
require_once __DIR__ . '/db.php';
require_once __DIR__ . '/auth.php';
require_once __DIR__ . '/int/h_api.php';
//require_once __DIR__ . '/int/phpqrcode/qrlib.php';
?>
<html xmlns="http://www.w3.org/1999/xhtml" >
<head>
	<meta http-equiv="content-type" content="text/html; charset=utf-8" />
	<meta charset="utf-8">
	<meta id="viewport" name="viewport" content="width=device-width, user-scalable=no, initial-scale=1.0, minimum-scale=1, maximum-scale=1">
    <meta name="theme-color" content="#1c1b21"/>
    <meta name="cleartype" content="on">
    <meta property="og:title" content="Hamrahang">
    <link rel="preload" as="image" href="">
	<title>Hamrahang</title>
	<link rel="manifest" href="/manifest.json">
	<link rel="icon" href="/favicon.png" type="image/png" sizes="16x16">
	<link rel="icon" href="/icon.png" type="image/png" sizes="256x256">
	<link rel="apple-touch-icon" href="/apple-icon.png" type="image/png" sizes="256x256">
	<link href="/main.css" rel="stylesheet" type="text/css" />
	<!-- Telegram.js -->	
	<script src="/js/telegram-web-app.js?v=9.0"></script>
<style>


.main-video {
    width: 100%;
    height: 100%;
    object-fit: contain;
    display: block;
}   

.button {
    border: none;
    box-shadow: none;
    cursor: pointer;
    font-family: inherit;
    outline: none;
    transition: all .25s ease;
    -webkit-transition: all .25s ease;
    -webkit-tap-highlight-color: transparent;
    align-items: center;
    display: flex;
    justify-content: center;
    position: relative;
    -webkit-user-select: none;
    -moz-user-select: none;
    user-select: none;
    width: 100%;
}

.icon {
    align-items: center;
    display: flex;
    justify-content: center;
}

.icon svg {
    height: 100%;
    width: 100%;
}

.fa {
    display: inline-block;
    font: normal normal normal 14px / 1 FontAwesome;
    font-size: inherit;
    text-rendering: auto;
    -webkit-font-smoothing: antialiased;
    -moz-osx-font-smoothing: grayscale;
}

.artists-list {
    display: flex;
    flex-direction: row;
    flex-wrap: wrap;
    column-gap: 0.5rem;
    overflow: hidden;
}

.artists-list .list {
    font-size: 1.5rem;
    display: flex;
    flex-wrap: nowrap;
    align-content: center;
    align-items: center;
    justify-content: flex-start;
    flex-direction: row;
}

.artists-list .list .thumbail {
    width: 60px;
    height: 60px;
    border-radius: 50% !important;
    background-color: transparent !important;
    color: transparent !important;
    box-shadow: 0 0.1rem 1rem rgba(0, 0, 0, 0.3);
}
.artists-list .list img {
    width: 60px;
    height: 60px;
    border-radius: 50% !important;
    background-color: transparent !important;
    color: transparent !important;

}

.artists-list .list span {
    margin: 0 5px;
    padding: 0 5px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

#hero{
    width: 240px;
    max-width: 240px;
    padding: 10px 5px;
    overflow-x: hidden;
    overflow-y: auto;
    scroll-behavior: smooth;
    scrollbar-width: none;
    box-sizing: border-box;
}

/* تامب هیرو: داخل عرض سایدبار بماند */
#hero .thumbail.artwork {
    width: 100%;
    max-width: 100%;
    margin: 0 auto;
    position: relative;
    overflow: hidden;
    box-sizing: border-box;
}
#hero .thumbail.artwork.ratio-1x1,
#hero .thumbail.artwork.rounded-circle {
    aspect-ratio: 1 / 1;
}
#hero .thumbail.artwork.rounded-circle {
    border-radius: 50%;
}
#hero .thumbail.artwork.ratio-16x9 {
    aspect-ratio: 16 / 9;
}
#hero .thumbail.artwork .placeholder {
    position: absolute;
    inset: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 0;
}
#hero .thumbail.artwork img {
    display: block;
    width: 100%;
    height: 100%;
    max-width: 100%;
    object-fit: cover;
    position: absolute;
    inset: 0;
    border-radius: inherit;
    background-color: transparent !important;
    color: transparent !important;
    pointer-events: none !important;
    -webkit-user-drag: none !important;
    z-index: 1;
}

#hero .content {
    margin-top: 10px;
    min-width: 0;
    width: 100%;
    padding: 5px;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
    align-items: stretch;
    flex-wrap: nowrap;
}

#hero .content .title {
    padding-top: 5px;
    overflow: hidden;
    word-break: break-word;
    line-clamp: 3;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    display: -webkit-box;
    text-overflow: ellipsis;
    white-space: normal;
    text-align: center;
    width: 100%;
}

#hero .artists-list .list {
    max-width: 100%;
    font-size: 1rem;
}

.carousel-controller {
    position: absolute;
    top: 0;
    bottom: 0;
    width: 60px;
    display: flex;
    align-items: center;
    pointer-events: none;
}

.carousel-controller.back {
    left: 0px;
    justify-content: flex-start;
}

.carousel-controller.next {
    right: 0px;
    justify-content: flex-end;
}

.carousel-button-container {
    width: 50px;
    height: 100%;

    display: flex;
    align-items: center;
    justify-content: center;
}

.carousel-button {
    width: 2.5rem;
    height: 2.5rem;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    color: #000000;
    cursor: pointer;
    pointer-events: auto;
    background: #ffffff;
    box-shadow: 0 .5rem 1rem rgba(0,0,0,.8);
    transition: all .3s ease;
}

.carousel-button svg {
    display: block;

    width: 20px;
    height: 20px;
}

.carousel-button:hover {
    color: #333333;
    /*background: rgba(0, 0, 0, 0.85);*/
}

.carousel-button.is-hidden {
    visibility: hidden;
    pointer-events: none;
}



.setting-tabs {
    display: table;
    width: 100%;
    table-layout: fixed;
}

.setting-tabs .active {
    color: #000000;
    background-color: #ffffff;
}

.setting-tabs {
    display: grid;
    grid-auto-flow: column;
    align-items: stretch;
    grid-template-rows: repeat(var(--grid-rows-count, 1), minmax(0, 1fr));
    gap: var(--grid-columns-gap);
    grid-gap: var(--grid-columns-gap);
    width: 100%;
    position: relative;
    overflow-x: auto;
    overflow-y: hidden;
    scroll-behavior: smooth;
    scrollbar-width: none;
    margin: 0;
    padding: 0;
}

.setting-tabs .item {
    display: inline-block;
    vertical-align: middle;
    text-align: center;
    position: relative;
    white-space: nowrap;
    padding: 7px;
    width: 100px;
    height: 100px;
    color: #ffffff;
    background-color: #000000;
    cursor: pointer;
    border-radius: 10px;
}

.setting-tabs .item.active {
    background-color: #800000;
    color: #fff;
}

.setting-tabs .item.active svg,
.setting-tabs .item:hover svg,
.setting-tabs .item:focus svg {
    transform: scale(2);
}

.setting-tabs .item .icon {
    height: 60px;
}

.setting-tabs .item .icon svg {
    width: 24px;
    height: 24px;
    transition: width 0.3s ease, height 0.3s ease;
}

.setting-content {
    padding: 0 1rem;
}
.setting-content .section-header{
    background-color: #333333;
}

.setting-content .setting-row{
    display: flex;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
}

.setting-title {
    font-size: 16px;
    font-weight: bold;
    color: #ffffff;
    padding: 10px 0 15px 0;
    border-bottom: 1px solid #444444;
}



.setting-item {
    position: relative;
    height: 45px;
    line-height: 45px;
    padding: 0 10px;
    margin-top: 5px;
    color: #ffffff;
    border-radius: 4px;
}

.setting-item input {
    position: absolute;
    right: 10px;
    top: 13px;
}

.setting-item:hover,
.setting-item:focus,
.setting-item.focused {
    background: #a70007;
}


/* ---- Settings accordion (FAQ-style like index) ---- */
.ha-settings-acc {
    display: flex;
    flex-direction: column;
    gap: 12px;
    max-width: 840px;
    margin: 0 auto;
    padding: 0 12px 2rem;
    width: 100%;
    box-sizing: border-box;
}
.ha-settings-details {
    background: #16181d;
    border: 1px solid rgba(255,255,255,0.1);
    border-radius: 14px;
    padding: 0 18px;
    transition: border-color .2s ease, background .2s ease;
}
.ha-settings-details[open] {
    border-color: rgba(29, 185, 84, 0.35);
    background: #1a1d24;
}
.ha-settings-summary {
    cursor: pointer;
    list-style: none;
    padding: 16px 0;
    font-weight: 700;
    font-size: 15px;
    display: flex;
    align-items: center;
    gap: 12px;
    color: #ececf1;
    user-select: none;
}
.ha-settings-summary::-webkit-details-marker { display: none; }
.ha-settings-summary::after {
    content: "+";
    margin-left: auto;
    font-size: 20px;
    color: rgba(255,255,255,0.45);
    transition: transform .2s ease, color .2s ease;
}
.ha-settings-details[open] > .ha-settings-summary::after {
    transform: rotate(45deg);
    color: #1db954;
}
.ha-settings-sum-icon {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 28px;
    height: 28px;
    flex-shrink: 0;
}
.ha-settings-sum-icon svg {
    width: 22px;
    height: 22px;
    transition: transform .25s ease;
}
.ha-settings-summary:hover .ha-settings-sum-icon svg,
.ha-settings-details[open] > .ha-settings-summary .ha-settings-sum-icon svg {
    transform: scale(1.45);
}
.ha-settings-sum-label { flex: 1; min-width: 0; }
/* آکاردئون نرم: grid 0fr→1fr (مدرن)؛ قدیمی‌ها بدون انیمیشن همان open */
.ha-settings-anim {
    display: grid;
    grid-template-rows: 0fr;
    transition: grid-template-rows 0.35s ease;
}
.ha-settings-details[open] > .ha-settings-anim {
    grid-template-rows: 1fr;
}
.ha-settings-anim > .ha-settings-body {
    overflow: hidden;
    min-height: 0;
}
@media (prefers-reduced-motion: reduce) {
    .ha-settings-anim {
        transition: none;
    }
}
.ha-settings-body {
    padding: 0 0 18px;
    min-width: 0;
}
.ha-settings-body .user-content {
    display: block;
    width: 100%;
}
.ha-settings-body .user-content .page-detail {
    width: 100%;
    max-width: 100%;
    padding: 0;
    margin: 0;
}
.ha-settings-body .account-actions {
    display: flex;
    flex-direction: column;
    gap: 10px;
    width: 100%;
    margin-top: 12px;
}
.ha-settings-body .account-actions .btn,
.ha-settings-body .setting-row .btn {
    display: flex !important;
    align-items: center;
    justify-content: center;
    width: 100% !important;
    max-width: 100%;
    min-height: 44px;
    margin: 0 !important;
    border-radius: 12px !important;
    box-sizing: border-box;
}
.ha-settings-body .setting-row {
    display: flex;
    flex-direction: column;
    gap: 10px;
    width: 100%;
    margin-top: 10px;
}
.ha-settings-nested {
    display: flex;
    flex-direction: column;
    gap: 10px;
    margin-top: 4px;
}
.ha-settings-nested .ha-settings-details {
    background: #12141a;
}

.ha-settings-foot-row {
    display: flex;
    flex-direction: row;
    flex-wrap: wrap;
    gap: 10px;
    align-items: stretch;
}
.ha-settings-foot-row > .btn,
.ha-settings-foot-row > a.btn {
    flex: 1 1 120px;
    width: auto !important;
    min-width: 0;
}
.ha-profile-view.is-hidden,
.ha-profile-edit.is-hidden,
.ha-profile-pass.is-hidden {
    display: none !important;
}

.ha-profile-email-row {
    display: flex;
    align-items: center;
    gap: 10px;
    flex-wrap: wrap;
    width: 100%;
    margin-top: 4px;
}
.ha-profile-email-row .ha-profile-email-text {
    flex: 1;
    min-width: 140px;
}
.ha-profile-email-row .btn {
    width: auto !important;
    min-width: 130px;
    flex-shrink: 0;
}
.ha-profile-head {
    display: grid;
    grid-template-columns: auto 1fr;
    gap: 16px;
    align-items: center;
    margin-bottom: 14px;
}
.ha-profile-avatar {
    position: relative;
    width: 88px;
    height: 88px;
    flex-shrink: 0;
}
.ha-profile-avatar .artwork {
    width: 88px;
    height: 88px;
    border-radius: 50%;
    overflow: hidden;
    position: relative;
}
.ha-profile-avatar .artwork .placeholder,
.ha-profile-avatar .artwork img {
    border-radius: 50%;
}
.ha-profile-avatar .artwork img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}
.ha-profile-avatar-edit {
    position: absolute;
    right: 0;
    bottom: 0;
    width: 30px;
    height: 30px;
    border-radius: 50%;
    background: #1db954;
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    border: 2px solid #12141a;
    z-index: 2;
}
.ha-profile-avatar-edit svg {
    width: 14px;
    height: 14px;
}
.ha-profile-info {
    min-width: 0;
}
.ha-profile-id-row {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 6px;
}
.ha-profile-id-row .ha-profile-id {
    flex: 1;
    min-width: 0;
    font-size: 13px;
    color: rgba(255,255,255,0.55);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.ha-profile-panel {
    margin-top: 12px;
}
.ha-profile-form-actions {
    display: flex;
    flex-direction: row;
    flex-wrap: wrap;
    gap: 10px;
    margin-top: 12px;
}
.ha-profile-form-actions > .btn {
    flex: 1 1 100px;
    width: auto !important;
}
.ha-profile-form-actions .btn-danger {
    background: rgba(255, 59, 48, 0.15) !important;
    border: 1px solid rgba(255, 59, 48, 0.35) !important;
    color: #ff8a80 !important;
}
@media (max-width: 640px) {
    .ha-profile-head {
        grid-template-columns: 1fr;
        justify-items: center;
        text-align: center;
    }
    .ha-profile-info { width: 100%; }
    .ha-profile-id-row { justify-content: center; }
}

.ha-settings-foot {
    margin-top: 14px;
    display: flex;
    flex-direction: column;
    gap: 10px;
}
.ha-settings-foot .btn,
.ha-settings-foot a.btn {
    text-decoration: none;
}
.ha-settings-body .setting-title {
    border-bottom: none;
    padding: 0 0 4px;
    font-size: 18px;
}
.ha-devices-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
}


.ha-pass-wrap {
    position: relative;
    width: 100%;
    display: block;
}
.ha-pass-wrap:has(input.is-hidden) {
    display: none !important;
}
.ha-pass-wrap input.input {
    padding-right: 48px !important;
}
.ha-pass-toggle {
    position: absolute;
    right: 10px;
    top: 50%;
    transform: translateY(-50%);
    width: 36px;
    height: 36px;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
    background: transparent;
    color: rgba(255,255,255,0.45);
    cursor: pointer;
    padding: 0;
    border-radius: 8px;
}
.ha-pass-toggle:hover {
    color: rgba(255,255,255,0.9);
    background: rgba(255,255,255,0.06);
}
.ha-pass-toggle svg {
    width: 20px;
    height: 20px;
}

.ha-count-row {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 14px;
    border-radius: 12px;
    background: rgba(255,255,255,0.04);
    border: 1px solid rgba(255,255,255,0.08);
    margin-bottom: 8px;
}
.ha-count-icon {
    width: 36px;
    height: 36px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    color: rgba(255,255,255,0.7);
}
.ha-count-icon svg {
    width: 20px !important;
    height: 20px !important;
    max-width: 20px;
    max-height: 20px;
}
.ha-count-title {
    flex: 1;
    min-width: 0;
    font-weight: 600;
    font-size: 14px;
    color: #ececf1;
}
.ha-count-num {
    flex-shrink: 0;
    font-weight: 700;
    font-size: 14px;
    color: rgba(255,255,255,0.55);
    min-width: 2ch;
    text-align: right;
}

.playlist-tab-list .section-container {
    margin-top: 0.5rem;
}
.playlist-tab-list .track-line-container{
    padding: 0;
}

.ha-device-row {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 14px;
    border-radius: 12px;
    background: rgba(255,255,255,0.04);
    border: 1px solid rgba(255,255,255,0.08);
}
.ha-device-row.is-current {
    border-color: rgba(29, 185, 84, 0.35);
    background: rgba(29, 185, 84, 0.08);
}
.ha-device-icon {
    width: 36px;
    height: 36px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    color: rgba(255,255,255,0.75);
}
.ha-device-icon svg {
    width: 22px;
    height: 22px;
}
.ha-device-info {
    flex: 1;
    min-width: 0;
}
.ha-device-title {
    font-weight: 600;
    font-size: 14px;
    color: #ececf1;
}
.ha-device-meta {
    font-size: 12px;
    color: rgba(255,255,255,0.45);
    margin-top: 2px;
}
.ha-device-revoke {
    flex-shrink: 0;
    width: auto !important;
    min-width: 96px;
    min-height: 38px !important;
    padding: 0 14px;
    margin: 0 !important;
}
.ha-device-badge {
    flex-shrink: 0;
    font-size: 12px;
    font-weight: 600;
    color: #1db954;
    padding: 6px 10px;
    border-radius: 999px;
    background: rgba(29, 185, 84, 0.12);
    border: 1px solid rgba(29, 185, 84, 0.28);
}

.ha-settings-body .setting-subtitle {
    color: rgba(255,255,255,0.55);
    font-size: 13px;
    margin-bottom: 4px;
}

/* legacy hooks kept minimal so old class names don't break */
.setting-tabs { display: none !important; }
.setting-content { padding: 0; }

/* ---- auth form (login / register) — ستونی مثل index login ---- */
.user-content .page-detail:has(.auth-form) {
    width: 100%;
    max-width: 400px;
    align-items: stretch;
    margin-left: auto;
    margin-right: auto;
}
.login-section.login-password-section {
    display: block;
    width: 100%;
    max-width: 400px;
    margin: 0.5rem auto 1rem;
    padding: 0;
}
.auth-form {
    display: flex !important;
    flex-direction: column !important;
    flex-wrap: nowrap !important;
    align-items: stretch !important;
    gap: 14px;
    width: 100%;
    max-width: 100%;
    box-sizing: border-box;
}
.auth-form > * {
    flex: 0 0 auto;
    width: 100%;
    max-width: 100%;
    box-sizing: border-box;
}
.auth-form .is-hidden,
.auth-form input.is-hidden,
.auth-form .btn.is-hidden,
.auth-form .auth-link.is-hidden,
.auth-form .login-error.is-hidden,
.auth-form .login-ok.is-hidden {
    display: none !important;
}
.user-content .page-detail .auth-form input.input:not(.is-hidden),
.auth-form input.input:not(.is-hidden),
.auth-form .input:not(.is-hidden) {
    display: block !important;
    float: none !important;
    width: 100% !important;
    max-width: 100% !important;
    box-sizing: border-box !important;
    margin: 0 !important;
    padding: 13px 15px !important;
    font-size: 14.5px !important;
    line-height: 1.4 !important;
    color: #ececf1 !important;
    background: #1c1f26 !important;
    border: 1px solid rgba(255, 255, 255, 0.14) !important;
    border-radius: 12px !important;
    outline: none !important;
    appearance: none !important;
    -webkit-appearance: none !important;
    transition: border-color .18s ease, box-shadow .18s ease, background .18s ease;
}
.user-content .page-detail .auth-form input.input::placeholder,
.auth-form input.input::placeholder {
    color: #6d7085 !important;
    opacity: 1;
}
.user-content .page-detail .auth-form input.input:hover,
.auth-form input.input:hover {
    background: #22262e !important;
    border-color: rgba(255, 255, 255, 0.22) !important;
}
.user-content .page-detail .auth-form input.input:focus,
.auth-form input.input:focus {
    background: #252a33 !important;
    border-color: #1db954 !important;
    box-shadow: 0 0 0 4px rgba(29, 185, 84, 0.15) !important;
}
.auth-form .btn {
    display: flex !important;
    align-items: center;
    justify-content: center;
    width: 100% !important;
    max-width: 100% !important;
    box-sizing: border-box;
    min-height: 46px;
    margin: 0 !important;
    border-radius: 12px !important;
    text-align: center;
}
.auth-form .btn-model-1 {
    margin-top: 2px !important;
}
.auth-form .btn-model-3 {
    background: transparent !important;
    border: 1px solid rgba(255, 255, 255, 0.16) !important;
}
.auth-form .login-error {
    display: block;
    padding: 11px 13px;
    border-radius: 11px;
    background: rgba(255, 92, 122, 0.12);
    border: 1px solid rgba(255, 92, 122, 0.3);
    color: #ff9db1;
    font-size: 13.5px;
    font-weight: 600;
    line-height: 1.4;
}
.auth-form .login-ok {
    display: block;
    padding: 11px 13px;
    border-radius: 11px;
    background: rgba(29, 185, 84, 0.12);
    border: 1px solid rgba(29, 185, 84, 0.28);
    color: #8de4a2;
    font-size: 13.5px;
    font-weight: 600;
    line-height: 1.4;
    margin: 0 !important;
}
.auth-form .auth-link {
    display: block;
    width: 100%;
    margin: 2px 0 0 !important;
    padding: 8px 0;
    color: rgba(255, 255, 255, 0.5);
    text-align: center;
    font-size: 13px;
    cursor: pointer;
    transition: color .15s ease;
}
.auth-form .auth-link:hover {
    color: #1db954;
}

.quality-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.quality-item {
    padding: 20px 24px;
    background-color: #1a1a1a;
    border-radius: 8px;
    font-size: 18px;
    cursor: pointer;
}

.quality-item.active {
    background-color: #e50914;
}

.ha-autoplay-setting {
    display: flex; align-items: center; justify-content: space-between;
    gap: 16px; min-height: 58px; margin-bottom: 10px; padding: 10px 16px 10px 20px;
    box-sizing: border-box; border-radius: 8px; background: #1a1a1a;
    color: #ffffff; cursor: pointer;
}
.ha-autoplay-setting:focus, .ha-autoplay-setting.focused {
    outline: 2px solid rgba(255,255,255,0.65); outline-offset: 1px;
}
.ha-autoplay-label { font-size: 16px; font-weight: 600; }
.ha-autoplay-switch {
    position: relative; width: 46px; height: 26px; flex: 0 0 46px;
    border-radius: 999px; background: #555555; transition: background .2s ease;
}
.ha-autoplay-switch-thumb {
    position: absolute; top: 3px; left: 3px; width: 20px; height: 20px;
    border-radius: 50%; background: #ffffff; transition: transform .2s ease;
}
.ha-autoplay-setting[aria-checked="true"] .ha-autoplay-switch { background: #1db954; }
.ha-autoplay-setting[aria-checked="true"] .ha-autoplay-switch-thumb { transform: translateX(20px); }

.button-row{
    display: flex;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
}

.user-content {
    display: flex;
    justify-content: center;
    flex-wrap: nowrap;
    align-items: center;
    align-content: center;
}
    
.user-content .page-detail {
    grid-area: headings;
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    align-content: flex-start;
    flex-wrap: nowrap;
    margin-top: 10px;
    min-width: 0;
    width: 50%;
    padding: 0 16px;
}

.user-content .page-detail input {
    margin-bottom: 1.5em;
}

.user-content .account-actions {
    display: flex;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
    width: 100%;
}

.pair-page {
    max-width: 420px;
    margin: 2rem auto;
    padding: 1rem;
    text-align: center;
}

.pair-hint {
    opacity: 0.75;
    margin-bottom: 1.25rem;
}

.pair-code-wrap {
    position: relative;
    margin: 1.5rem 0;
    cursor: text;
}

.pair-code-hidden {
    position: absolute;
    opacity: 0;
    width: 1px;
    height: 1px;
    border: 0;
    padding: 0;
    margin: 0;
    /* یا کل ردیف را بپوشاند تا موبایل کیبورد باز شود: */
    /* inset: 0; width: 100%; height: 100%; opacity: 0; */
}

.pair-code-cells {
    display: flex;
    justify-content: center;
    gap: 0.5rem;
    direction: ltr;
}

.pair-code-cell {
    width: 2.5rem;
    height: 3rem;
    line-height: 3rem;
    text-align: center;
    font-size: 1.5rem;
    font-weight: 600;
    border-bottom: 2px solid rgba(255, 255, 255, 0.35);
    color: inherit;
    user-select: none;
}

.pair-code-cell.filled {
    border-bottom-color: currentColor;
}

.pair-code-cell.pair-code-error {
    color: #e74c3c;
    border-bottom-color: #e74c3c;
}

.pair-error {
    color: #e74c3c;
    margin: 0.75rem 0;
    display: block;
}

.pair-auth-host {
    margin-top: 1.5rem;
    text-align: start;
}

.pair-success-actions {
    display: flex;
    gap: 0.75rem;
    justify-content: center;
    margin-top: 1rem;
}

.search-recent {
    display: flex;
    flex-wrap: wrap;
    padding: 0 1rem;
    gap: 0.5rem;
}
.search-recent-item {
    cursor: pointer;
}

@media (max-width: 768px) {

    .carousel-controller {
        display: none;
    }
    
    .carousel-container {
        scroll-snap-type: x mandatory;
    }

    .carousel-container > * {
        scroll-snap-align: start;
    }
    .setting-tabs .item{
        height: auto;
    }
    
    .setting-tabs .item .icon {
        display: none;
    }
    
    .user-content .page-detail {
        width: 100%;
        padding: 0;
    }

}

.play-pause{
    flex-direction: row;
    align-items: center;
    justify-content: center;
    display: flex;
    cursor: pointer;
}

.maxminplayer {
    display: flex;
    justify-content: center;
    align-content: center;
    text-align: center;
    align-items: center;
    width: 30px;
    height: 22px;
    background-color: #000;
    position: absolute;
    top: -22px;
    right: 13px;
    padding: 0px;
    border-radius: 5px 5px 0 0;
    border-top: 1px solid #a73537;
    border-left: 1px solid #a73537;
    border-right: 1px solid #a73537;
    box-shadow: 0 0 4px 4px #1c1f2433;
    -webkit-box-shadow: 0 0 2px 2px rgba(0, 0, 0, .5);
    box-shadow: 0 0 2px 2px rgba(0, 0, 0, .5);
}

.time{
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 7px;

}

.play-pause span1 {
    display: flex;
    flex-direction: row;
    justify-content: center;
    align-items: center;
    width: 50px;
    height: 50px;
    padding: 0;
    margin: 0;
    background-color: #fff;
    font-size: 1.2rem;
    color: #000;
    border-radius: 50%;
    transition: all .3s ease
}

.play-pause span1:hover {
    scale: .9
} 

.wlap {    
    width: 2.5rem;
    height: 2.5rem;
    border-radius: 9999px;
    position: absolute;
    border-width: 3px;
    border-style: solid;
    border-color: #3d3d3d #3d3d3d #ffffff;
    border-image: initial;
    animation: 0.8s linear 0s infinite normal none running spin;
}

.spin {
    animation: spin 2s linear infinite;
    animation-direction: reverse
}

@keyframes spin-thumb {
    from { transform: rotate(0deg); }
    to   { transform: rotate(360deg); }
}

.player-art-spin img {
    animation: spin-thumb 21s linear infinite;
    animation-play-state: paused;
}

.player-art-spin.is-playing img {
    animation-play-state: running;
}

@keyframes spin {
    0% {
        transform: rotate(0deg)
    }

    to {
        transform: rotate(359deg)
    }
}

.page-detail-header-container.video-page-header{
    display: grid;
    grid-template-areas:         "artwork"        "headings";
    grid-template-columns: 1fr;
    grid-template-rows: auto;
}


/* ---------------------------------------------------------
   13. PLAYER BOX / FOOTER / CONTROLS
   --------------------------------------------------------- */

/* تامب انر فول‌اسکرین — راست/پایین ۷۰px؛ فقط وقتی تصویر دارد پر می‌شود */
#player .player-owner {
    position: absolute;
    right: 1.25rem;
    bottom: 1.25rem;
    width: 70px;
    height: 70px;
    border-radius: 12px;
    overflow: hidden;
    z-index: 9;
    pointer-events: none;
    box-sizing: border-box;
    opacity: 1;
    visibility: visible;
    -webkit-transition: opacity 0.35s ease, visibility 0.35s ease;
    -o-transition: opacity 0.35s ease, visibility 0.35s ease;
    transition: opacity 0.35s ease, visibility 0.35s ease;
}
#player .player-owner img {
    display: block;
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: inherit;
}

/*
 * Soft show/hide for player-box shell + owner thumb (CSS only fade).
 * Global .vis-none is display:none — override so opacity can transition.
 * Owner visible when controls are auto-hidden (.controls-hidden).
 */
#player-box.player-box {
    opacity: 1;
    visibility: visible;
    -webkit-transition: opacity 0.35s ease, visibility 0.35s ease;
    -o-transition: opacity 0.35s ease, visibility 0.35s ease;
    transition: opacity 0.35s ease, visibility 0.35s ease;
}
#player-box.player-box.vis-none,
#player .player-owner.vis-none {
    display: block !important;
    opacity: 0;
    visibility: hidden;
    pointer-events: none;
}

.player-box {
    position: absolute;
    height: 100%;
    width: 100%;
    top: 0;
    left: 0;
    z-index: 10;
    pointer-events: none; /* فقط کنترل‌ها رویداد می‌گیرند تا تاچ به stage برسد */
}
.player-box .player-head,
.player-box .player-footer,
.player-box .player-progress,
.player-box .player-panel,
.player-box #BackToHome,
.player-box .btn,
.player-box .seekbar,
.player-box .form-range,
.player-box input[type="range"] {
    pointer-events: auto;
}
.player-box .player-progress,
.player-box .seekbar {
    z-index: 12;
}
.player-box input[type="range"].form-range {
    pointer-events: auto !important;
    touch-action: none;
    cursor: pointer;
}
.player {
    display: flex;
    position: relative;
    height: 100%;
    height: -webkit-fill-available;
    min-width: -webkit-fill-available;
    width: 100%;
    transition: 0.3s;
}
#player .btn {
    padding: 0.5rem;
    color: #ffffff;
}

#player .btn.active {
    border-color: #ffffff;
}

#player .btn:hover,
#player .btn:focus {
    background: #a70000;
}

#player .btn img {
    height: 100%;
    width: 100%;
}

.head-left {
    float: left;
    position: fixed;
    top: 1rem;
    left: 1rem;
    z-index: 2;
    pointer-events: auto;
}
#BackToHome {
    z-index: 41;
    pointer-events: auto !important;
    position: relative;
}
#player-box.controls-hidden #BackToHome {
    opacity: 1;
    pointer-events: auto !important;
}

.player-footer {
    display: grid;
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    top: auto;
    width: 100%;
    height: auto;
    z-index: 2;
    padding: 8px 12px;
    box-sizing: border-box;
    background: linear-gradient(transparent, rgba(0, 0, 0, 0.75));
    margin: 0;
    grid-template-columns: auto 1fr auto;
}

.player-control {
    display: flex;
    flex-direction: row;
    justify-content: center;
    align-self: end;
    min-width: 0;
    width: 100%;
    margin-top: 10px;
    align-items: center;
    flex-wrap: nowrap;
}

/* ---- player in-shell panel (settings / sources / queue) ---- */
.player-panel {
    position: absolute;
    left: 0; right: 0; bottom: 0;
    height: auto;
    max-height: 100%;
    z-index: 30;
    background: rgba(18, 18, 22, 0.98);
    border-radius: 16px 16px 0 0;
    padding: 0;
    overflow: hidden;
    display: flex;
    flex-direction: column;
    box-shadow: 0 -8px 28px rgba(0,0,0,0.45);
    transform: translateY(110%);
    transition: transform 0.25s ease;
}
.player-panel.is-open {
    transform: translateY(0);
}
.player-panel-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 14px 8px;
    flex-shrink: 0;
    background: rgba(18, 18, 22, 0.98);
    z-index: 2;
}
.player-panel-head .title {
    font-weight: 600;
    font-size: 15px;
}
.player-panel-head .close {
    cursor: pointer;
    padding: 6px;
    opacity: 0.85;
}
.player-panel-tabs {
    display: flex;
    gap: 8px;
    padding: 0 14px 10px;
    flex-shrink: 0;
    background: rgba(18, 18, 22, 0.98);
    z-index: 2;
}
#player-panel-body {
    flex: 1 1 auto;
    min-height: 0;
    overflow: auto;
    padding: 4px 14px 20px;
    /* scrollbar — WebKit */
    scrollbar-width: thin;
    scrollbar-color: rgba(255,255,255,0.28) transparent;
}
#player-panel-body::-webkit-scrollbar {
    width: 6px;
}
#player-panel-body::-webkit-scrollbar-track {
    background: transparent;
}
#player-panel-body::-webkit-scrollbar-thumb {
    background: rgba(255,255,255,0.22);
    border-radius: 999px;
}
#player-panel-body::-webkit-scrollbar-thumb:hover {
    background: rgba(215, 6, 71, 0.7);
}
/* scrollbar عمومی پنل‌های مشابه داخل پلیر */
.player-panel * {
    scrollbar-width: thin;
    scrollbar-color: rgba(255,255,255,0.28) transparent;
}
.player-panel *::-webkit-scrollbar {
    width: 6px;
    height: 6px;
}
.player-panel *::-webkit-scrollbar-track {
    background: transparent;
}
.player-panel *::-webkit-scrollbar-thumb {
    background: rgba(255,255,255,0.22);
    border-radius: 999px;
}
.player-panel *::-webkit-scrollbar-thumb:hover {
    background: rgba(215, 6, 71, 0.7);
}
.player-queue-list {
    display: flex;
    flex-direction: column;
    gap: 6px;
}
.player-queue-row {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 8px 10px;
    border-radius: 10px;
    background: rgba(255,255,255,0.04);
    min-height: 56px;
}
.player-queue-row.playing {
    background: rgba(215, 6, 71, 0.22);
    outline: 1px solid rgba(215, 6, 71, 0.45);
}
.player-queue-row .pq-num {
    width: 22px;
    text-align: center;
    font-size: 13px;
    opacity: 0.85;
    flex-shrink: 0;
}
.player-queue-row .pq-thumb {
    width: 48px;
    height: 48px;
    border-radius: 8px;
    overflow: hidden;
    flex-shrink: 0;
    background: rgba(255,255,255,0.08);
    display: flex;
    align-items: center;
    justify-content: center;
}
.player-queue-row .pq-thumb img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}
.player-queue-row .pq-meta {
    flex: 1;
    min-width: 0;
}
.player-queue-row .pq-meta .n1 {
    font-size: 13px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}
.player-queue-row .pq-meta .n1 .alt-names {
    opacity: 0.4;
    margin-left: 4px;
}
.player-queue-row .pq-meta .n2 {
    font-size: 11px;
    opacity: 0.7;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}
.player-queue-row .pq-date,
.player-queue-row .pq-dur {
    flex-shrink: 0;
    font-size: 11px;
    opacity: 0.75;
    white-space: nowrap;
    font-variant-numeric: tabular-nums;
}
.player-queue-row .pq-date {
    width: 92px;
    text-align: center;
}
.player-queue-row .pq-dur {
    width: 44px;
    text-align: right;
}
.player-queue-row .pq-actions {
    display: flex;
    flex-direction: column;
    gap: 2px;
    flex-shrink: 0;
}
.player-queue-row .pq-actions .more-btn {
    cursor: pointer;
    padding: 2px;
    opacity: 0.85;
}
.player-queue-row .pq-remove {
    cursor: pointer;
    font-size: 11px;
    opacity: 0.75;
    padding: 4px 6px;
    border-radius: 6px;
    background: rgba(255,255,255,0.06);
    flex-shrink: 0;
}
/* max-queue track-line: fixed columns for date/duration */
.track-line-queue-container .track-line .meta .date {
    min-width: 92px;
    text-align: center;
    font-variant-numeric: tabular-nums;
}
.track-line-queue-container .track-line .meta .duration {
    min-width: 44px;
    text-align: right;
    font-variant-numeric: tabular-nums;
}
.track-line-queue-container .track-line .title .alt-names {
    opacity: 0.4;
    margin-left: 4px;
    font-weight: normal;
}
.track-line-queue-container .track-line .artwork {
    width: 52px;
    min-width: 52px;
}

.player-panel-tabs .tab {
    padding: 6px 12px;
    border-radius: 999px;
    font-size: 13px;
    cursor: pointer;
    background: rgba(255,255,255,0.06);
}
.player-panel-tabs .tab.active {
    background: rgba(215, 6, 71, 0.85);
}
.player-panel-section {
    margin-bottom: 16px;
}
.player-panel-section .sec-title {
    font-size: 12px;
    opacity: 0.7;
    margin-bottom: 8px;
    text-transform: uppercase;
    letter-spacing: 0.04em;
}
.player-toggle-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px 4px;
    border-bottom: 1px solid rgba(255,255,255,0.06);
    gap: 12px;
}
.player-toggle-row .label {
    font-size: 14px;
}
.player-toggle {
    width: 42px;
    height: 24px;
    border-radius: 999px;
    background: rgba(255,255,255,0.15);
    position: relative;
    cursor: pointer;
    flex-shrink: 0;
    transition: background 0.2s;
}
.player-toggle span {
    position: absolute;
    top: 3px;
    left: 3px;
    width: 18px;
    height: 18px;
    border-radius: 50%;
    background: #fff;
    transition: transform 0.2s;
}
.player-toggle.on {
    background: rgba(215, 6, 71, 0.9);
}
.player-toggle.on span {
    transform: translateX(18px);
}
.player-quality-list,
.player-source-list {
    display: flex;
    flex-direction: column;
    gap: 6px;
}
.player-quality-item,
.player-source-row {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 8px 10px;
    border-radius: 10px;
    cursor: pointer;
    background: rgba(255,255,255,0.04);
}
.player-quality-item.active,
.player-source-row.active {
    background: rgba(215, 6, 71, 0.22);
    outline: 1px solid rgba(215, 6, 71, 0.45);
}
.player-source-row .ps-num {
    width: 22px;
    text-align: center;
    font-size: 13px;
    opacity: 0.8;
    flex-shrink: 0;
}
.player-source-row .ps-thumb {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    overflow: hidden;
    flex-shrink: 0;
    background: rgba(255,255,255,0.08);
    display: flex;
    align-items: center;
    justify-content: center;
}
.player-source-row .ps-thumb img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}
.player-source-row .ps-meta {
    flex: 1;
    min-width: 0;
    font-size: 13px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}
.player-source-row .ps-num svg {
    width: 16px;
    height: 16px;
    display: block;
    margin: 0 auto;
}
.player-source-row .ps-code {
    min-width: 2.4em;
    flex-shrink: 0;
    font-size: 13px;
    font-weight: 600;
    opacity: 0.92;
    text-align: start;
}
.player-source-row .ps-meta .ps-native {
    opacity: 0.75;
    font-weight: 400;
}
.player-font-size {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
}
.player-font-size .fs-btn {
    padding: 6px 12px;
    border-radius: 8px;
    background: rgba(255,255,255,0.06);
    cursor: pointer;
    font-size: 13px;
}
.player-font-size .fs-btn.active {
    background: rgba(215, 6, 71, 0.85);
}
#player-box.controls-hidden .player-footer,
#player-box.controls-hidden .player-progress,
#player-box.controls-hidden .player-head {
    opacity: 0;
    pointer-events: none;
    transition: opacity 0.35s ease;
}
/* دکمه بک حتی با مخفی بودن کنترلر قابل کلیک بماند */
#player-box.controls-hidden .player-head #BackToHome,
#player-box.controls-hidden .head-left {
    opacity: 1;
    pointer-events: auto;
}
#player-box .player-footer,
#player-box .player-progress,
#player-box .player-head {
    transition: opacity 0.25s ease;
}
#media-stage .thumbail.player-art-spin {
    border-radius: 50%;
    overflow: hidden;
}
#media-stage .thumbail.player-art-spin img {
    border-radius: 50%;
}

.player-setting {
    display: flex;
    min-width: 0;
    margin: 0;
    flex-wrap: nowrap;
    align-content: center;
    justify-content: center;
    align-items: center;
    flex-wrap: nowrap;

}

#player-box .play,
#player-box .back {
    margin-left: 0;
}

#player-box .fullscreen,
#player-box .back {
    height: 3rem;
    width: 3rem;
    padding: 0.5rem;
    text-align: -webkit-center;
    align-content: center;
}

.player-progress {
    position: absolute;
    display: grid;
    grid-template-columns: auto 1fr auto;
    left: 20px;
    right: 20px;
    bottom: 70px;
    height: 30px;
    align-content: center;
    grid-auto-flow: column;
    gap: 1.3rem;
    justify-content: center;
}

.player-progress .current-time {
    font-size: 24px;
    width: 45px;
}

.player-progress .duration {
    font-size: 24px;
    width: 45px;
}

#player .seekbar{
  width: 100%;
  align-content: center;
}

#player .player-progress input {
    z-index: 1;
    opacity: 1;
    width: 100%;
    height: 1rem;
    margin: 0;
    padding: 0;
    direction: ltr;
    background: transparent !important;
}

#player .player-progress input[type=range] {
    height: 20px;
    margin: 0;
    width: 100%;
    padding: 0;
    accent-color: #fff;
    background-color: transparent;
    -webkit-appearance: none;
    -moz-appearance: none;
    appearance: none;
}

.focused {
    background: #d70647;
    outline: none;
}

#media-stage h1 {
    font-size: calc(2rem + 1.5vw);
    margin: 0;
}

#media-stage h1:after {
    position: absolute;
    width: 100%;
    height: 100%;
    bottom: 24px;
    left: 0;
    z-index: -1;
    transform: scaleY(-1);
    transform-origin: bottom;
    content: attr(data-content);
    background: linear-gradient(to bottom, rgba(0, 0, 0, 0) 30%, rgba(94, 94, 94, .5) 80%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
}

#media-stage .page-detail-header-container .thumbail {
    justify-self: center;
}

.media-stage-title-wrap {
    position: relative;
    z-index: 1;
    padding-top: 8px;
    text-align: center;
}
.media-stage-header {
    justify-content: center;
}
.media-stage-artists {
    display: flex;
    padding: 8px 12px 0;
    flex-direction: column;
}
.media-stage-artists .artists-list {
    justify-content: center;
}
.media-stage-about {
    position: relative;
    z-index: 1;
}
.media-stage-about .about-container .text1 {
    opacity: 0.7;
    font-size: 12px;
}

.maximum-player-container {
    position: relative;
    display: flex;
    flex-direction: column;
    width: 100%;
}
.maximum-player-lyrics {
    display: none;
    flex-direction: column;
    width: 100%;
    flex: 1 1 auto;
    min-height: 0;
    padding: 0 var(--main-padding-x, 1rem);
    padding-bottom: 100px;
    box-sizing: border-box;
    z-index: 12;
    background: var(--bs-body-bg, #121216);
    overflow: hidden;
}
.maximum-player-lyrics.is-open {
    display: flex;
}
/* lyrics-only: کیو مخفی + ارتفاع کامل برای پنل لیریک (بدون absolute تا ارتفاع نپرد) */
.maximum-player-wrapper.ha-lyrics-only .maximum-player-queue {
    display: none !important;
}
.maximum-player-wrapper.ha-lyrics-only .maximum-player-mobile,
.maximum-player-wrapper.ha-lyrics-only .mini-lyric {
    display: none !important;
}
.maximum-player-wrapper.ha-lyrics-only .maximum-player-scroll-area,
.maximum-player-wrapper.ha-lyrics-only .maximum-player-container {
    height: 100%;
    min-height: 100%;
    width: 100%;
    max-width: none;
    align-items: stretch;
}
.maximum-player-wrapper.ha-lyrics-only .maximum-player-lyrics.is-open {
    flex: 1 1 auto;
    height: 100%;
    min-height: 100%;
}
.maximum-player-lyrics .header {
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    gap: 6px;
    padding: 8px 0 10px;
    background-color: var(--bs-body-bg, #121216);
    z-index: 2;
}
.maximum-player-lyrics .header .header-row {
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
    gap: 10px;
    width: 100%;
    min-width: 0;
}
.maximum-player-lyrics .header .header-row-main {
    min-height: 36px;
}
.maximum-player-lyrics .header .header-row-tools {
    flex-wrap: wrap;
    gap: 8px 12px;
}
.maximum-player-lyrics .header .title {
    font-size: .95rem;
    font-weight: 600;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    min-width: 0;
    flex: 1 1 auto;
    max-width: none;
}
.maximum-player-lyrics .header .buttons {
    display: flex;
    flex-direction: row;
    justify-content: flex-end;
    align-items: center;
    gap: 6px;
    flex-shrink: 0;
}
.maximum-player-lyrics .header .buttons .button {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 30px;
    height: 30px;
    background-color: #fff;
    border-radius: 50%;
    color: #000;
    cursor: pointer;
}
.lyric-size-slider {
    display: flex;
    align-items: center;
    gap: 8px;
    flex: 1 1 140px;
    min-width: 120px;
    max-width: 220px;
}
.lyric-size-slider .lz-lab {
    font-size: 11px;
    opacity: 0.7;
    flex-shrink: 0;
    width: 18px;
    text-align: center;
}
.lyric-size-slider input[type="range"] {
    flex: 1 1 auto;
    min-width: 0;
    height: 4px;
    accent-color: #d70647;
    cursor: pointer;
}
.lyric-font-keys {
    display: flex;
    flex-direction: row;
    gap: 6px;
    flex-shrink: 0;
}
.lyric-font-keys .fs-btn {
    padding: 5px 9px;
    border-radius: 8px;
    background: rgba(255,255,255,0.06);
    cursor: pointer;
    font-size: 12px;
    line-height: 1;
    user-select: none;
}
.lyric-font-keys .fs-btn.active {
    background: rgba(215, 6, 71, 0.85);
}
/* اسکین لیریک فقط روی باکس‌های opt-in
   اولویت: --ha-lyric-box-size (per-box) → --ha-lyric-size (سراسری از ستینگ) */
.ha-lyric-skin,
[data-ha-lyric-skin] {
    font-size: var(--ha-lyric-box-size, var(--ha-lyric-size, 16px));
    font-family: var(--ha-lyric-font, inherit);
}
.ha-lyric-skin .ha-lrc-line,
[data-ha-lyric-skin] .ha-lrc-line {
    font-size: inherit;
    font-family: inherit;
}
/* لایه اسکرول‌پذیر محتوا — فونت بزرگ اسکرول را خراب نکند */
.maximum-player-lyrics .max-lyrics-body {
    flex: 1 1 auto;
    min-height: 0;
    overflow-y: auto;
    overflow-x: hidden;
    -webkit-overflow-scrolling: touch;
    padding: 4px 0 24px;
    scrollbar-width: none;
}
.maximum-player-lyrics .max-lyrics-body .ha-lrc {
    max-height: none;
}
#media-stage-lyric.ha-lyric-skin,
#media-stage-lyric[data-ha-lyric-skin] {
    font-size: var(--ha-lyric-size, 16px);
    font-family: var(--ha-lyric-font, inherit);
}

/* ---- Lyrics engine (LRC) ---- */
.ha-lrc {
    flex-direction: column;
    text-align: center;
    direction: rtl;
}
.ha-lrc-line {
    opacity: 0.38;
    transition: opacity 0.25s ease, color 0.25s ease, transform 0.25s ease;
    line-height: 1.55;
    padding: 2px 8px;
    cursor: pointer;
    user-select: none;
}
.ha-lrc-line.active {
    opacity: 1;
    color: #fff;
    font-weight: 600;
    transform: scale(1.04);
}
.ha-lrc-line.past {
    opacity: 0.55;
}
.ha-lrc.static .ha-lrc-line {
    opacity: 0.9;
    cursor: default;
    transform: none;
    font-weight: normal;
}
.ha-lrc-empty {
    opacity: 0.5;
    text-align: center;
    padding: 1rem;
    font-size: 13px;
}
/* حالت خطی — فقط خط فعلی با فید نرم */
.ha-lrc.ha-lrc--line {
    display: block;
    min-height: 3.2em;
    position: relative;
    overflow: hidden;
    padding: 12px 8px;
}
.ha-lrc-line-stage {
    position: relative;
    min-height: 2.4em;
    display: flex;
    align-items: center;
    justify-content: center;
}
.ha-lrc-fade {
    position: absolute;
    left: 0; right: 0;
    text-align: center;
    line-height: 1.5;
    padding: 4px 10px;
    font-weight: 600;
    color: #fff;
    opacity: 0;
    transform: translateY(6px);
    transition: opacity 0.35s ease, transform 0.35s ease;
    pointer-events: none;
}
.ha-lrc-fade.is-in {
    opacity: 1;
    transform: translateY(0);
    pointer-events: auto;
    position: relative;
}
.ha-lrc-fade.is-out {
    opacity: 0;
    transform: translateY(-6px);
}
/* حالت فوکوس — قبلی / فعلی / بعدی */
.ha-lrc.ha-lrc--focus {
    padding: 8px 4px;
}
.ha-lrc.ha-lrc--focus .ha-lrc-line {
    opacity: 0;
    max-height: 0;
    padding: 0 8px;
    overflow: hidden;
    transform: scale(0.96);
    transition: opacity 0.35s ease, transform 0.35s ease, max-height 0.35s ease, padding 0.35s ease;
}
.ha-lrc.ha-lrc--focus .ha-lrc-line.is-near {
    opacity: 0.4;
    max-height: 4em;
    padding: 4px 8px;
    transform: scale(0.96);
}
.ha-lrc.ha-lrc--focus .ha-lrc-line.active {
    opacity: 1;
    max-height: 5em;
    padding: 6px 8px;
    transform: scale(1.06);
    font-weight: 700;
}
/* حالت کارت — فقط فعلی داخل باکس نرم */
.ha-lrc.ha-lrc--card {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 4.5em;
    padding: 12px;
}
.ha-lrc-card-box {
    width: 100%;
    max-width: 520px;
    padding: 14px 18px;
    border-radius: 14px;
    background: rgba(255,255,255,0.08);
    border: 1px solid rgba(255,255,255,0.1);
    box-shadow: 0 8px 28px rgba(0,0,0,0.25);
    min-height: 2.8em;
    display: flex;
    align-items: center;
    justify-content: center;
}
.ha-lrc-card-box .ha-lrc-fade {
    position: relative;
    left: auto; right: auto;
}
.media-stage-lyric .ha-lrc {
    overflow-x: hidden;
    overflow-y: auto;
    scroll-behavior: smooth;
    overscroll-behavior: contain;
    padding: 8px 4px 24px;
    scrollbar-width: none;          /* Firefox */
    -ms-overflow-style: none;       /* legacy Edge */
}
.media-stage-lyric .ha-lrc::-webkit-scrollbar {
    width: 0;
    height: 0;
    display: none;                  /* Chrome/Safari */
}
.media-stage-lyric .ha-lrc.ha-lrc--line,
.media-stage-lyric .ha-lrc.ha-lrc--card {
    max-height: none;
    overflow: visible;
}
.page-detail-header-container .lyric .ha-lrc,
.page-lyric-box .lyric .ha-lrc{
    text-align: center;
    max-height: 40vh;
    overflow-x: hidden;
    overflow-y: auto;
    scroll-behavior: smooth;
    overscroll-behavior: contain;
    padding: 0.5rem 0.75rem 1rem;
    scrollbar-width: none;
    -ms-overflow-style: none;
}
.page-detail-header-container .lyric .ha-lrc::-webkit-scrollbar,
.page-lyric-box .lyric .ha-lrc::-webkit-scrollbar{
    width: 0;
    height: 0;
    display: none;
}
.page-detail-header-container .lyric .ha-lrc.ha-lrc--line,
.page-lyric-box .lyric .ha-lrc.ha-lrc--line,
.page-detail-header-container .lyric .ha-lrc.ha-lrc--card {
    max-height: none;
    overflow: visible;
}
.media-stage-lyric.is-hidden,
#media-stage-lyric.is-hidden {
    display: none !important;
}
.media-stage-lyric {
    display: inline-block;
    position: absolute;
    width: 100%;
    bottom: 50px;
    z-index: 2;
    box-sizing: border-box;
    padding: 8px 16px 100px;
    font-size: var(--ha-lyric-size, 16px);
    pointer-events: auto;
}
.video-stage { max-width: 650px;position: relative; background: #000; overflow: hidden; }
.video-stage.ratio {
    position: relative;
    display: block;
}
.video-stage-thumb { position: absolute; inset: 0; z-index: 0; }
.video-stage-thumb img { width: 100%; height: 100%; object-fit: cover; }
.video-stage-slot { position: absolute; inset: 0; z-index: 1; }
.video-stage.is-playing .video-stage-thumb { display: none; }
.video-stage .video-inline-controls {
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    top: auto;
    width: 100%;
    height: auto;
    z-index: 2;
    padding: 8px 12px;
    box-sizing: border-box;
    background: linear-gradient(transparent, rgba(0, 0, 0, 0.75));
    margin: 0;
}
.video-inline-seek {
    width: 100%;
    display: block;
    margin-bottom: 6px;
}
.video-inline-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    color: #fff;
    font-size: 12px;
}
.video-inline-actions {
    display: flex;
    align-items: center;
    gap: 10px;
}
.video-inline-st,
.video-inline-fs {
    cursor: pointer;
    width: 28px;
    height: 28px;
    display: flex;
    align-items: center;
    justify-content: center;
}
.video-inline-lyrics {
    position: absolute;
    left: 0;
    right: 0;
    bottom: 12%;
    z-index: 3;
    width: 100%;
    box-sizing: border-box;
    padding: 8px 16px;
    text-align: center;
    pointer-events: none;
    font-size: var(--ha-lyric-size, 16px);
    text-shadow: 0 2px 8px rgba(0,0,0,0.95);
}

.video-inline-lyrics .ha-lrc {
    max-height: none;
    overflow: visible;
    padding: 0;
}

.video-inline-lyrics .ha-lrc-line-stage {
    min-height: 2.4em;
}

.video-inline-lyrics .ha-lrc-fade {
    pointer-events: none;
}

.media-stage{
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    z-index: 1;
}
.media-stage .stage-bg{
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    background-size: cover;
    background-position: center;
    background-repeat: no-repeat;
    filter: blur(24px);
    transform: scale(1.1);
    opacity: 0.55;
    z-index: 0;
    pointer-events: none;
}
.media-stage #detailes-container,
.media-stage .playlist-container {
    position: relative;
    z-index: 1;
}
.vis-none {
    display: none;
    visibility: hidden;
}

/* ---- download sources list (CRBW) ---- */
.download-sources {
    padding: 0.25rem 0 0.75rem;
}
.download-source-list {
    display: flex;
    flex-direction: column;
    gap: 4px;
}
.download-source-row {
    display: flex;
    align-items: center;
    gap: 12px;
    min-height: 52px;
    padding: 8px 14px;
    cursor: pointer;
    border-radius: 12px;
    transition: background-color .15s ease;
}
.download-source-row:hover,
.download-source-row:active {
    background-color: hsla(0, 0%, 100%, .06);
}
.download-source-row .ds-thumb {
    width: 40px;
    height: 40px;
    flex: none;
    display: flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    border-radius: 50%;
    background: hsla(0, 0%, 100%, .07);
}
.download-source-row .ds-thumb img,
.download-source-row .ds-thumb .placeholder {
    width: 40px;
    height: 40px;
    object-fit: cover;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
}
.download-source-row .ds-thumb .placeholder svg {
    width: 22px;
    height: 22px;
    opacity: 0.65;
}
.download-source-row .ds-meta {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    justify-content: center;
}
.download-source-row .ds-owner-name {
    font-size: 14px;
    font-weight: 500;
    line-height: 1.3;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    color: hsla(0, 0%, 100%, .92);
}
.bit-badge {
    flex: none;
    margin-left: auto;
    min-width: 48px;
    text-align: center;
    font-size: 12px;
    font-weight: 600;
    letter-spacing: 0.02em;
    padding: 5px 11px;
    border-radius: 999px;
    border: 1px solid hsla(0, 0%, 100%, .12);
    background: hsla(0, 0%, 100%, .08);
    color: #cbd5e1;
}
/* audio */
.bit-badge.bit-a-320 { background: #a78bfa33; color: #c4b5fd; border-color: #a78bfa55; }
.bit-badge.bit-a-128 { background: #22c55e33; color: #86efac; border-color: #22c55e55; }
.bit-badge.bit-a-96  { background: #3b82f633; color: #93c5fd; border-color: #3b82f655; }
/* video */
.bit-badge.bit-v-1024 { background: #ef444433; color: #fca5a5; border-color: #ef444455; }
.bit-badge.bit-v-720  { background: #ec489933; color: #f9a8d4; border-color: #ec489955; }
.bit-badge.bit-v-480  { background: #f9731633; color: #fdba74; border-color: #f9731655; }
.bit-badge.bit-muted  { background: #64748b33; color: #94a3b8; border-color: #64748b44; }
</style>    
</head>
<body>
<main class="ln">
    <div class="sidebar">
        <div class="sidebar-content">
            <!-- built by CRSB() -->
        </div>
    </div>
    <div class="main-container">
        <div class="topbar-container">
            <div class="desktop-navigation"><!-- CRTB --></div>
            <!-- search built by CRTB -->
        </div>
        <div class="main-content" >
            <div class="gradient-color-container vis-none"><div class="page-gradient-layer"></div></div>
        </div>
        <div class="minimize-player-wrapper"><!-- CRMP --></div>
        <div class="maximum-player-wrapper"><!-- CRMX --></div>
        <div class="maximum-player-desktop vis-none"><!-- CRDX --></div>
        <footer class="main-footer"><!-- CRFT --></footer>
    </div>
    <div class="navbar-m"><!-- CRNB --></div>
</main>
<div id="player" class="player vis-none">
    <!-- media in HTML: video reparents between page stage and fullscreen shell -->
    <video id="vply" class="main-video vis-none" playsinline></video>
    <audio id="aply" class="main-audio vis-none" src="" preload="metadata"></audio>
    <!-- media-stage + chrome built by CRPL() -->
    <div id="player-box" class="player-box vis-none"></div>
</div>
<script>
/*
(function () {
    // remove serviceWorker
    if (navigator.serviceWorker &&
        navigator.serviceWorker.getRegistrations) {

        navigator.serviceWorker.getRegistrations()
            .then(function (registrations) {

                for (var i = 0; i < registrations.length; i++) {

                    registrations[i].unregister();

                }

            });

    }

    if (window.caches) {

        caches.delete("hamrahang-v1");

    }

})();
*/
/*
(function () {
    // register serviceWorker
    if (
        navigator.serviceWorker &&
        navigator.serviceWorker.register
    ) {

        navigator.serviceWorker.register("/sw.js")
            .then(function (registration) {

                self._next.pwa = self._next.pwa || {};
                self._next.pwa.registered = true;

                console.log(
                    "Service Worker registered:",
                    registration.scope
                );

            })
            .catch(function (error) {

                console.error(
                    "Service Worker registration failed:",
                    error
                );

            });

    }

})();*/
</script>
<script>
(function () {
    
    self._next = self._next || [];
    var SN = self._next;

    SN.version = SN.version || "1.0.0";
    
    SN.config = SN.config || {};
    SN.config.home = "https://hamrahang.ir/";
    SN.config.api = "https://hamrahang.ir/";

    SN.state = SN.state || {};
    SN.state.ready = false;
    SN.state.online = navigator.onLine !== false;

    SN.user = SN.user || [];
    SN.page = SN.page || [];
    SN.player = SN.player || [];
    SN.cache = SN.cache || [];
    
    SN.dom = SN.dom || {};
    
    SN.pwa = SN.pwa || {};
    SN.pwa.supported = false;
    SN.pwa.registered = false;
    
    // Browser online/offline state
    window.addEventListener("online", function () {

        SN.state.online = true;

        console.log("Hamrahang: online");

    }, false);
    
    window.addEventListener("offline", function () {

        SN.state.online = false;

        console.log("Hamrahang: offline");

    }, false);
    

    // DOM Ready
    function ready(callback) {

        if (document.readyState === "loading") {

            document.addEventListener(
                "DOMContentLoaded",
                callback,
                false
            );

        } else {

            callback();

        }
    }
    
    ready(function () {

        SN.dom.app = document.getElementById("app");

        SN.state.ready = true;

        console.log(
            "Hamrahang application ready"
        );

        console.log(
            "Version:",
            SN.version
        );

        console.log(
            "Online:",
            SN.state.online
        );

    });

})(); 
</script>

<script>
(function () {

    self._next = self._next || [];

    var SN = self._next;

    SN.user = SN.user || [];
    SN.user.fv = SN.user.fv || [];


    /*
     * ==========================================
     * Hamrahang
     * ==========================================
     */

    var HP = "https://hamrahang.ir/";


    /*
     * ==========================================
     * API
     * ==========================================
     */

    function gu(td) {

        var xhr = new XMLHttpRequest();

        xhr.open(
            "GET",
            HP + "?_qjs=ui&" + td,
            true
        );

        xhr.onreadystatechange = function () {

            if (xhr.readyState !== 4) {
                return;
            }

            if (xhr.status >= 200 && xhr.status < 300) {

                var jd;

                try {

                    jd = JSON.parse(
                        xhr.responseText
                    );

                } catch (e) {

                    console.error(
                        "Invalid JSON response"
                    );

                    return;
                }

                SN.user = jd;

                console.log(jd);

            } else {

                console.error(
                    "Response status: " + xhr.status
                );
            }
        };

        xhr.onerror = function () {

            console.error(
                "Network error"
            );

        };

        xhr.send(null);
    }


    /*
     * ==========================================
     * Telegram WebApp
     * ==========================================
     */

    var tlgrm = null;

    if (
        window.Telegram &&
        window.Telegram.WebApp
    ) {

        tlgrm = window.Telegram.WebApp;

        tlgrm.ready();
        tlgrm.expand();

        if (tlgrm.setHeaderColor) {
            tlgrm.setHeaderColor("#1c1b21");
        }

        if (tlgrm.setBackgroundColor) {
            tlgrm.setBackgroundColor("#1c1b21");
        }


        /*
         * Telegram initData
         */

        if (tlgrm.initData) {
            gu(tlgrm.initData);
        }

    }


    /*
     * ==========================================
     * PHP Session
     * ==========================================
     */

<?php
if (!empty($_SESSION['loggedin'])) {

    echo "SN.user.id = '" . json_encode((string)($_SESSION['tlg_id'] ?? '')) . "';";
    echo "SN.user.nn = '" . json_encode((string)($_SESSION['tlg_nn'] ?? '')) . "';";
    echo "SN.user.fn = '" . json_encode((string)($_SESSION['tlg_fn'] ?? '')) . "';";
    echo "SN.user.ln = '" . json_encode((string)($_SESSION['tlg_ln'] ?? '')) . "';";
    echo "SN.user.jd = '" . json_encode((string)($_SESSION['tlg_jd'] ?? '')) . "';";
    echo "SN.user.ap = '" . json_encode((string)($_SESSION['tlg_ap'] ?? '')) . "';";
    echo "SN.user.rf = '" . json_encode((string)($_SESSION['tlg_rf'] ?? '')) . "';";
}
?>


    /*
     * ==========================================
     * Debug
     * ==========================================
     */

    console.log(tlgrm);
    console.log(self);

})();
</script>

<script>

    var BTNback = document.querySelector(".back");
    var BTNforward = document.querySelector(".forward");
    
    if (BTNback) {
        BTNback.addEventListener("click", function () {
            window.history.back();
        });
    }
    
    if (BTNforward) {
        BTNforward.addEventListener("click", function () {
            window.history.forward();
        });
    }
    

        
        
!function(){"use strict";        
        
        /*document.addEventListener("DOMContentLoaded", function() { 
        console.log(2222);
        }
 console.log('Page has been loaded completely');
        document.addEventListener('readystatechange', event => {
            if (event.target.readyState === 'loading') {
                console.log('page is loading..'');
            } else if (event.target.readyState === 'interactive') {
                console.log('DOM tree has been loaded');
            } else if (event.target.readyState === 'complete') {
                console.log('Page has been loaded completely');
            }
        });
 */         

    // Helper
    
    // وب مدرن: native Object.assign
    // TV (tv.hamrahang.ir) جداست و می‌تواند پلی‌فیل ES5 خودش را نگه دارد
    var OA = Object.assign;

    var SN=self._next;    
    var e,a={},l={};
    var MCLN = document.querySelector(".ln");
    var MCTR = document.querySelector(".main-container");
    var MCNT = document.querySelector(".main-content");

    const Video = document.getElementById('vply');      // یا .main-video
    const Audio = document.getElementById('aply');      // یا .main-audio
    const Player = document.getElementById('player');

    
    var HP = "https://hamrahang.ir/";
    var CDN = "https://cdn.hamrahang.ir";
    var CDNMP3 = "https://cdn.hamrahang.ir/mp3/"; 
    var HA = "/artist/";
    var HS = "/song/";
    var HV = "/video/";
    var HSU = "https://hamrahang.ir/song/";
    var HL = "/album/";
    var HPL = "/playlist/";
    var HSR = "/search/";
	var HLV = "/live/";
    var UT = "https://cdn.hamrahang.ir/thumb/";
    var HPLU = "https://hamrahang.ir/playlist/";
    var aaa = ["New Tracks"];

    var svg_dot = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path stroke="none" d="M0 0h24v24H0z" fill="none"></path><path d="M12 12m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0"></path><path d="M12 19m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0"></path><path d="M12 5m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0"></path></svg>';
    var svg_rdo = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="width: 26px; height: 26px;"><path d="M12 12l0 .01"></path><path d="M14.828 9.172a4 4 0 0 1 0 5.656"></path><path d="M17.657 6.343a8 8 0 0 1 0 11.314"></path><path d="M9.168 14.828a4 4 0 0 1 0 -5.656"></path><path d="M6.337 17.657a8 8 0 0 1 0 -11.314"></path></svg>';
    var svg_ply = '<svg version="1.1" width="22" height="22" viewBox="0 0 64 64" fill="currentColor" style="width:22px;height:22px"><path d="M18.4,57V7l39.3,25L18.4,57z"></path></svg>';
    var svg_pus = '<svg version="1.1" width="22" height="22" viewBox="0 0 64 64" fill="currentColor" style="width: 20px; height: 20px;"><path d="M39.1,57V7h14.3v50H39.1z M10.6,57V7h14.3v50H10.6z"></path></svg>';
    var svg_dsk = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" ><path d="M12 12m-9 0a9 9 0 1 0 18 0a9 9 0 1 0 -18 0"></path><path d="M12 12m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0"></path><path d="M7 12a5 5 0 0 1 5 -5"></path><path d="M12 17a5 5 0 0 0 5 -5"></path></svg>';
    var svg_sng = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="width: 100px; height: 100px;"><path d="M12 12m-9 0a9 9 0 1 0 18 0a9 9 0 1 0 -18 0"></path><path d="M12 12m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0"></path><path d="M7 12a5 5 0 0 1 5 -5"></path><path d="M12 17a5 5 0 0 0 5 -5"></path></svg>';
    var svg_sfb = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="width: 20px; height: 20px;"><path d="M5 12l14 0"></path><path d="M13 18l6 -6"></path><path d="M13 6l6 6"></path></svg>';
    var svg_src = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="width: 20px; height: 20px;"><path d="M10 10m-7 0a7 7 0 1 0 14 0a7 7 0 1 0 -14 0"></path><path d="M21 21l-6 -6"></path></svg>';
    var svg_eql = '<div class="playing-eq"><span class="playing-eq-bar playing-eq-bar1"></span><span class="playing-eq-bar playing-eq-bar2"></span><span class="playing-eq-bar playing-eq-bar3"></span></div>';
    var svg_tlg = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" style="width:22px;height:22px" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round"><path d="M21.9453125,2.7646484c-0.4393311-0.3643188-1.0431519-0.4580688-1.5722656-0.2441406L2.4560547,9.7539062c-0.788147,0.3244019-1.1640625,1.2263184-0.8396606,2.0144043c0.1677856,0.4075928,0.50177,0.723938,0.9177856,0.8693848l3.8652344,1.34375l2.0947266,6.9257812c0.0042114,0.0140991,0.0171509,0.0227051,0.022583,0.0362549c0.0216675,0.0552368,0.0533447,0.1060791,0.0933228,0.1499023c0.0148926,0.0176392,0.0311279,0.0341797,0.0484619,0.0494385c0.0521851,0.043335,0.112793,0.0753784,0.1779785,0.0940552c0.0099487,0.0029297,0.0166016,0.0117798,0.0267334,0.0140991l0.0058594-0.0002441l0.0029297,0.0012207c0.0333862,0.0074463,0.0674438,0.0110474,0.1015625,0.0107422c0.0446167-0.0015869,0.0888672-0.0092773,0.1313477-0.0228882c0.0082397-0.0022583,0.0165405-0.0016479,0.0245972-0.0043335c0.0725708-0.0255737,0.1381226-0.067627,0.1915283-0.1229248c0.0062256-0.0062256,0.015686-0.0073242,0.0216675-0.013916l3.0136719-3.3251953l4.3964844,3.4042969C17.0200195,21.3865967,17.3493652,21.500061,17.6884155,21.5c0.7333984-0.0001221,1.3664551-0.513855,1.5175781-1.2314453L22.46875,4.2509766C22.5817871,3.6968994,22.3805542,3.1256104,21.9453125,2.7646484z M9.5878906,15.2949219l-0.7072144,3.4367676l-1.4748535-4.8778076l7.3148804-3.809021l-4.9970703,4.9971313C9.654541,15.111145,9.6073608,15.1990967,9.5878906,15.2949219z M18.2265625,20.0673828c-0.0383301,0.184082-0.1696777,0.335022-0.3466797,0.3984375c-0.1729736,0.0665283-0.3682861,0.0368652-0.5136719-0.078125l-4.7636719-3.6884766c-0.2062378-0.159668-0.5006104-0.133728-0.6757812,0.0595703l-2.0956421,2.3121948l0.7059937-3.4274292l7.1884766-7.1894531c0.1953735-0.1950073,0.1956787-0.5114136,0.0006714-0.7067261c-0.1542358-0.1546021-0.3909912-0.1911011-0.5846558-0.0901489L6.7782593,13.053894l-3.9169312-1.3615112C2.6478271,11.6221313,2.5026245,11.4239502,2.5,11.1992188c-0.0103149-0.2263184,0.1236572-0.4343872,0.3339844-0.5185547l17.9140625-7.2324219c0.1871338-0.0794067,0.4030762-0.0461426,0.5576172,0.0859375c0.1538086,0.1241455,0.2244873,0.3244019,0.1826172,0.5175781L18.2265625,20.0673828z"></path></svg>';
    var svg_stg = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-settings shell-nav-icon" aria-hidden="true" data-variant="outline"><path d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z"></path><circle cx="12" cy="12" r="3"></circle></svg>';
    var svg_edit = '<svg version="1.1" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 20h9"></path><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1l1-4L16.5 3.5z"></path></svg>';
    var svg_hist = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12a9 9 0 1 0 9-9"></path><path d="M3 3v6h6"></path><path d="M12 7v5l3 3"></path></svg>';
    var svg_eye = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><path d="M2 12s3.5-7 10-7s10 7 10 7s-3.5 7-10 7s-10-7-10-7z"></path><circle cx="12" cy="12" r="3"></circle></svg>';
    var svg_eye_off = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3l18 18"></path><path d="M10.6 10.6a3 3 0 0 0 4.2 4.2"></path><path d="M9.9 5.1A10.4 10.4 0 0 1 12 5c6.5 0 10 7 10 7a17.6 17.6 0 0 1-2.2 3.1"></path><path d="M6.1 6.1C3.8 7.8 2 12 2 12s3.5 7 10 7a10.4 10.4 0 0 0 4.1-.8"></path></svg>';
    var svg_phone = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><rect x="7" y="2" width="10" height="20" rx="2"></rect><line x1="12" y1="18" x2="12.01" y2="18"></line></svg>';
    var svg_tv = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><rect x="2" y="3" width="20" height="14" rx="2"></rect><line x1="8" y1="21" x2="16" y2="21"></line><line x1="12" y1="17" x2="12" y2="21"></line></svg>';
    var svg_devices = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><rect x="2" y="3" width="20" height="14" rx="2"></rect><path d="M8 21h8"></path><path d="M12 17v4"></path><rect x="16" y="8" width="5" height="8" rx="1"></rect></svg>';
    var svg_logo = '<svg fill="currentColor" version="1.1" viewBox="0 0 302.45 104.79"><defs><style>.cls-1,.cls-3{fill:#fff;}.cls-1{fill-rule:evenodd;}.cls-2{fill:#1a1b1c;}</style></defs><g id="Layer_2" data-name="Layer 2"><g id="Layer_1-2" data-name="Layer 1"><g id="radio"><polygon class="cls-1" points="30.55 0 61.09 30.55 259.22 30.55 302.45 73.75 271.91 104.29 241.36 73.75 43.22 73.75 0 30.55 30.55 0 30.55 0"/><path class="cls-2" d="M82.18,66.67H74.67V53.47H64.49v13.2H57V36.86h7.51V47.77H74.67V36.86h7.51V66.67Zm163.29,0H238V53.47H227.79v13.2h-7.51V36.86h7.51V47.77H238V36.86h7.51V66.67ZM104,59.37V53.51c-1.47.15-2.66.28-3.56.39a11.3,11.3,0,0,0-2.67.64A3.7,3.7,0,0,0,96,55.75a3.42,3.42,0,0,0-.63,2.16,3.09,3.09,0,0,0,1,2.71,5.32,5.32,0,0,0,3.1.74,5.68,5.68,0,0,0,2.32-.52A7.39,7.39,0,0,0,104,59.37Zm0,4.33c-.6.5-1.14,1-1.6,1.35a10.44,10.44,0,0,1-1.91,1.19,12.67,12.67,0,0,1-2.27.89,12.31,12.31,0,0,1-3.09.3A8.19,8.19,0,0,1,89,64.93a8.6,8.6,0,0,1-2.45-6.29,9.22,9.22,0,0,1,1.24-5,8.6,8.6,0,0,1,3.57-3.05A19,19,0,0,1,97,49q3.29-.44,7.06-.69V48.1a3.28,3.28,0,0,0-1.7-3.19,11.45,11.45,0,0,0-5.1-.89,14.09,14.09,0,0,0-3.6.56,30.51,30.51,0,0,0-4,1.43h-.74V39.25c.86-.25,2.25-.55,4.18-.89a33.51,33.51,0,0,1,5.83-.51q7.23,0,10.52,2.41c2.21,1.61,3.3,4.05,3.3,7.35V66.67H104v-3Zm48.62,3v-14c0-1.38,0-2.54-.07-3.48a7.06,7.06,0,0,0-.45-2.32,2.55,2.55,0,0,0-1.17-1.31,4.93,4.93,0,0,0-2.21-.4,4.81,4.81,0,0,0-2,.43,14.45,14.45,0,0,0-2.13,1.23V66.67h-8.73v-14c0-1.36,0-2.51-.08-3.47a7.29,7.29,0,0,0-.47-2.33,2.55,2.55,0,0,0-1.17-1.31,4.82,4.82,0,0,0-2.18-.4,4.73,4.73,0,0,0-2.1.5,14.51,14.51,0,0,0-2,1.16V66.67h-8.73V38.72h8.73v3.09a23.44,23.44,0,0,1,4-2.83,8.88,8.88,0,0,1,4.26-1,8.32,8.32,0,0,1,4.51,1.21,7.68,7.68,0,0,1,3,3.64,25.3,25.3,0,0,1,4.75-3.6,9.3,9.3,0,0,1,8-.63A6.55,6.55,0,0,1,159,40.45a8.61,8.61,0,0,1,1.76,3.19,16.48,16.48,0,0,1,.58,4.84V66.67Zm34-19.69h-.73a6.15,6.15,0,0,0-1.45-.27c-.63-.06-1.34-.08-2.1-.08a11.58,11.58,0,0,0-2.89.39,28,28,0,0,0-2.94.95v18.7h-8.73V38.72h8.73v4c.4-.36.95-.82,1.67-1.37A15.21,15.21,0,0,1,180.15,40a11.41,11.41,0,0,1,2.22-1,7.51,7.51,0,0,1,2.39-.41l.94,0,1,.08V47Zm18.71,12.39V53.51c-1.46.15-2.65.28-3.55.39a11.49,11.49,0,0,0-2.68.64,3.79,3.79,0,0,0-1.77,1.21,3.48,3.48,0,0,0-.62,2.16,3.08,3.08,0,0,0,1,2.71,5.37,5.37,0,0,0,3.11.74,5.68,5.68,0,0,0,2.32-.52,7.22,7.22,0,0,0,2.15-1.47Zm0,4.33-1.6,1.35a10,10,0,0,1-1.9,1.19,13,13,0,0,1-2.27.89,12.41,12.41,0,0,1-3.09.3,8.23,8.23,0,0,1-6.15-2.5,8.6,8.6,0,0,1-2.45-6.29,9.13,9.13,0,0,1,1.25-5,8.47,8.47,0,0,1,3.57-3.05,18.78,18.78,0,0,1,5.64-1.6q3.28-.44,7-.69V48.1a3.28,3.28,0,0,0-1.7-3.19,11.38,11.38,0,0,0-5.09-.89,14.09,14.09,0,0,0-3.6.56A30.65,30.65,0,0,0,191,46h-.74V39.25c.87-.25,2.26-.55,4.19-.89a33.43,33.43,0,0,1,5.83-.51q7.22,0,10.52,2.41c2.2,1.61,3.3,4.05,3.3,7.35V66.67h-8.73v-3Z"/><path class="cls-3" d="M109.91,104.29h-5.83l-1.52-4.85h-8.1l-1.53,4.85H87.24l8.09-24h6.5ZM101.2,95l-2.69-8.59L95.81,95Z"/><path class="cls-3" d="M132.69,104.29H127V93.72h-8.33v10.57h-5.65v-24h5.65v8.78H127V80.3h5.65Z"/><path class="cls-3" d="M158.51,104.29h-5.84l-1.52-4.85h-8.1l-1.53,4.85h-5.69l8.09-24h6.5ZM149.79,95l-2.69-8.59L144.41,95Z"/><path class="cls-3" d="M181.56,104.29h-5.44l-9.29-16.46v16.46h-5.18v-24h6.75l8,13.75V80.3h5.18Z"/><path class="cls-3" d="M206.51,102.92a27,27,0,0,1-3.9,1.25,19.13,19.13,0,0,1-4.84.62q-5.58,0-8.74-3.32t-3.16-9.2a12.67,12.67,0,0,1,3.19-9q3.18-3.42,8.89-3.43a19.57,19.57,0,0,1,4.12.43,17.6,17.6,0,0,1,4.35,1.7v5.62h-.63l-1.21-1a13.73,13.73,0,0,0-1.53-1.06,9.93,9.93,0,0,0-2-.89,8,8,0,0,0-2.42-.37,7.2,7.2,0,0,0-2.72.49,6.2,6.2,0,0,0-2.19,1.48,6.76,6.76,0,0,0-1.46,2.46,10.06,10.06,0,0,0-.54,3.44,8.71,8.71,0,0,0,1.93,6.09,7.34,7.34,0,0,0,5.69,2.11l.71,0c.26,0,.5,0,.71,0v-4.7h-4.36V91.08h10.1Z"/></g></g></g></svg>';
    var svg_home = '<svg style="margin-right:10px;width:22px;height:22px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="currentColor"><path d="M21,21.9h-5c-0.5,0-0.9-0.4-0.9-0.9v-4c0-1.7-1.4-3.1-3.1-3.1c-1.7,0-3.1,1.4-3.1,3.1v4c0,0.5-0.4,0.9-0.9,0.9H3    c-0.5,0-0.9-0.4-0.9-0.9v-9.6c0-0.5,0.2-1,0.6-1.3l8-7.1c0,0,0,0,0.1,0c0.7-0.5,1.8-0.5,2.5,0l8,7.1c0.4,0.3,0.7,0.8,0.7,1.4V21    C21.9,21.5,21.5,21.9,21,21.9z M3.9,21L3.9,21L3.9,21z"></path></svg>';
    var svg_trd = '<svg style="margin-right:10px;width:22px;height:22px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M18.918 8.174c2.56 4.982 .501 11.656 -5.38 12.626c-7.702 1.687 -12.84 -7.716 -7.054 -13.229c.309 -.305 1.161 -1.095 1.516 -1.349c0 .528 .27 3.475 1 3.167c3 0 4 -4.222 3.587 -7.389c2.7 1.411 4.987 3.376 6.331 6.174z"></path></svg>';
    var svg_srh = '<svg style="margin-right:10px;width:22px;height:22px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M10 10m-7 0a7 7 0 1 0 14 0a7 7 0 1 0 -14 0"></path><path d="M21 21l-6 -6"></path></svg>';
    var svg_evt = '<svg style="margin-right:10px;width:22px;height:22px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M6,21c-1.7,0-3-1.3-3-3V6c0-1.7,1.3-3,3-3h12c1.7,0,3,1.3,3,3v12c0,1.7-1.3,3-3,3H6z"></path><path d="M9,13.8c0,1.7,1.3,3,3,3s3-1.3,3-3s-1.3-3-3-3S9,12.2,9,13.8"></path><path d="M15,13.8V7.3"></path></svg>';
    var svg_lib = '<svg style="margin-right:10px;width:22px;height:22px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M8 7a4 4 0 1 0 8 0a4 4 0 0 0 -8 0"></path><path d="M6 21v-2a4 4 0 0 1 4 -4h4a4 4 0 0 1 4 4v2"></path></svg>';
    var svg_acc = '<svg style="margin-right:10px;width:22px;height:22px" version="1.1" width="22"  height="22" fill="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><g id="SVGRepo_bgCarrier" stroke-width="0"></g><g id="SVGRepo_tracerCarrier" stroke-linecap="round" stroke-linejoin="round"></g><g id="SVGRepo_iconCarrier"><title><span>Account Settings</span></title><path d="M9.6,3.32a3.86,3.86,0,1,0,3.86,3.85A3.85,3.85,0,0,0,9.6,3.32M16.35,11a.26.26,0,0,0-.25.21l-.18,1.27a4.63,4.63,0,0,0-.82.45l-1.2-.48a.3.3,0,0,0-.3.13l-1,1.66a.24.24,0,0,0,.06.31l1,.79a3.94,3.94,0,0,0,0,1l-1,.79a.23.23,0,0,0-.06.3l1,1.67c.06.13.19.13.3.13l1.2-.49a3.85,3.85,0,0,0,.82.46l.18,1.27a.24.24,0,0,0,.25.2h1.93a.24.24,0,0,0,.23-.2l.18-1.27a5,5,0,0,0,.81-.46l1.19.49c.12,0,.25,0,.32-.13l1-1.67a.23.23,0,0,0-.06-.3l-1-.79a4,4,0,0,0,0-.49,2.67,2.67,0,0,0,0-.48l1-.79a.25.25,0,0,0,.06-.31l-1-1.66c-.06-.13-.19-.13-.31-.13L19.5,13a4.07,4.07,0,0,0-.82-.45l-.18-1.27a.23.23,0,0,0-.22-.21H16.46M9.71,13C5.45,13,2,14.7,2,16.83v1.92h9.33a6.65,6.65,0,0,1,0-5.69A13.56,13.56,0,0,0,9.71,13m7.6,1.43a1.45,1.45,0,1,1,0,2.89,1.45,1.45,0,0,1,0-2.89Z"></path></g></svg>';
    var svg_liv = '<svg version="1.1" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" ><path d="M4.9 19.1C1 15.2 1 8.8 4.9 4.9"></path><path d="M7.8 16.2c-2.3-2.3-2.3-6.1 0-8.5"></path><circle cx="12" cy="12" r="2"></circle><path d="M16.2 7.8c2.3 2.3 2.3 6.1 0 8.5"></path><path d="M19.1 4.9C23 8.8 23 15.1 19.1 19"></path></svg>';

    var svg_ins = '<svg style="width:22px;height:22px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path stroke="none" d="M0 0h24v24H0z" fill="none"></path><path d="M4 8a4 4 0 0 1 4 -4h8a4 4 0 0 1 4 4v8a4 4 0 0 1 -4 4h-8a4 4 0 0 1 -4 -4z"></path><path d="M9 12a3 3 0 1 0 6 0a3 3 0 0 0 -6 0"></path><path d="M16.5 7.5v.01"></path></svg>';
    var svg_tl2 = '<svg version="1.1" width="24" height="24" viewBox="0 0 24 24" ><path d="m1.95617055 11.392196c5.77764656-2.42328736 9.63031585-4.02086673 11.55800785-4.79273807 5.5039525-2.20384954 6.6476266-2.5866818 7.3930574-2.59932314.1639507-.00278035.5305319.0363352.7679878.22182361.2005031.15662277.2556695.36819788.2820684.51669348.026399.1484956.0592719.48677234.0331404.75109194-.2982611 3.0169019-1.5888322 10.33812718-2.2454015 13.71710898-.2778191 1.4297738-.8288514 1.7357846-1.3584441 1.7826999-1.1509274.1019576-2.0208916-.5588425-3.1356211-1.2622918-1.7443316-1.1007592-2.3854935-1.3972358-4.0786694-2.4713734-1.95675765-1.2413519-.8891962-1.8911034.2259543-3.0061212.2918402-.2918054 5.3989024-4.83750096 5.497052-5.24030969.0122753-.05037796-.1557336-.55407742-.2716182-.65323489-.1158847-.09915747-.2869204-.06524947-.4103446-.03828214-.17495.03822537-2.9615423 1.81132342-8.35977698 5.31929412-.79096496.5228681-1.50739646.7776269-2.1492945.7642766-.70764107-.0147176-2.06885864-.3851791-3.08078398-.7018404-1.24116762-.388398-1.69932554-.5713149-1.61342745-1.2309348.04474105-.3435709.36011227-.7024173.94611366-1.0765391z" fill="#fff" fill-rule="evenodd"/></svg>';
    var svg_ytb = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" style="width:22px;height:22px" stroke-linecap="round" stroke-linejoin="round"><path d="M2 8a4 4 0 0 1 4 -4h12a4 4 0 0 1 4 4v8a4 4 0 0 1 -4 4h-12a4 4 0 0 1 -4 -4v-8z"></path><path d="M10 9l5 3l-5 3z"></path></svg>';
    var svg_a2p = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M3 12a9 9 0 1 0 18 0a9 9 0 0 0 -18 0"></path><path d="M9 12h6"></path><path d="M12 9v6"></path></svg>';
    var svg_r2p = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M3 12a9 9 0 1 0 18 0a9 9 0 0 0 -18 0"></path><path d="M9 12h6"></path></svg>';
    var svg_g2a = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M7,7c0,2.2,1.8,4,4,4s4-1.8,4-4s-1.8-4-4-4S7,4.8,7,7"></path><path d="M5,21v-2c0-2.2,1.8-4,4-4h3"></path><path d="M14.8,18.5c0,1.4,1.2,2.6,2.6,2.6c1.4,0,2.6-1.2,2.6-2.6c0-1.4-1.2-2.6-2.6-2.6C16,15.9,14.8,17.1,14.8,18.5"></path><path d="M20,18.5V12"></path></svg>';
    var svg_g2s = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M6.8,16.2c0,1.7,1.3,3,3,3s3-1.3,3-3s-1.3-3-3-3S6.8,14.6,6.8,16.2"></path><path d="M12.8,16.2V4.8l4.3,0"></path></svg>';
    var svg_don = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M4 17v2a2 2 0 0 0 2 2h12a2 2 0 0 0 2 -2v-2"></path><path d="M7 11l5 5l5 -5"></path><path d="M12 4l0 12"></path></svg>';
    var svg_cmt = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M8 9h8"></path><path d="M8 13h6"></path><path d="M9 18h-3a3 3 0 0 1 -3 -3v-8a3 3 0 0 1 3 -3h12a3 3 0 0 1 3 3v8a3 3 0 0 1 -3 3h-3l-3 3l-3 -3z"></path></svg>';
    var svg_lik = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M19.5 12.572l-7.5 7.428l-7.5 -7.428a5 5 0 1 1 7.5 -6.566a5 5 0 1 1 7.5 6.572"></path></svg>';
    var svg_lik2= '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="currentColor" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M19.5 12.572l-7.5 7.428l-7.5 -7.428a5 5 0 1 1 7.5 -6.566a5 5 0 1 1 7.5 6.572"></path></svg>';
    var svg_shr = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M6 12m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0"></path><path d="M18 6m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0"></path><path d="M18 18m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0"></path><path d="M8.7 10.7l6.6 -3.4"></path><path d="M8.7 13.3l6.6 3.4"></path></svg>';
    var svg_app = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M12 21h-4a2 2 0 0 1 -2 -2v-14a2 2 0 0 1 2 -2h8a2 2 0 0 1 2 2v8"></path><path d="M11 4h2"></path><path d="M16 22l5 -5"></path><path d="M21 21.5v-4.5h-4.5"></path><path d="M12 17v.01"></path></svg>';
    var svg_inf = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M3,12c0,5,4,9,9,9s9-4,9-9s-4-9-9-9S3,7,3,12"></path><path d="M12 7C12.5523 7 13 7.44772 13 8V13C13 13.5523 12.5523 14 12 14C11.4477 14 11 13.5523 11 13V8C11 7.44772 11.4477 7 12 7Z"></path><path d="M12 17C12.5523 17 13 16.5523 13 16C13 15.4477 12.5523 15 12 15C11.4477 15 11 15.4477 11 16C11 16.5523 11.4477 17 12 17Z" ></path></svg>';
    var svg_cpl = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M3,12c0,5,4,9,9,9s9-4,9-9s-4-9-9-9S3,7,3,12"></path><path d="M10.5,15l5-3l-5-3V15z"></path></svg>';
    var svg_sha = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="width: 20px; height: 20px;"><path d="M6 12m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0"></path><path d="M18 6m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0"></path><path d="M18 18m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0"></path><path d="M8.7 10.7l6.6 -3.4"></path><path d="M8.7 13.3l6.6 3.4"></path></svg>';
    var svg_tru = '<svg version="1.1" width="24" height="24" viewBox="0 0 48 48" enable-background="new 0 0 48 48"><circle fill="#4CAF50" cx="24" cy="24" r="21"/><polygon fill="#CCFF90" points="34.6,14.6 21,28.2 15.4,22.6 12.6,25.4 21,33.8 37.4,17.4"/></svg>';
    var svg_adp = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="width: 60px; height: 60px;"><path d="M3 12a9 9 0 1 0 18 0a9 9 0 0 0 -18 0"></path><path d="M9 12h6"></path><path d="M12 9v6"></path></svg>';
    var svg_lrc = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M16.5 19c.246 0 .45.183.492.412L17 19.5a.5.5 0 01-.5.5h-14a.5.5 0 010-1h14zm3-5c.245 0 .45.183.492.412L20 14.5c0 .276-.228.5-.5.5h-17a.505.505 0 01-.5-.5c0-.276.228-.5.5-.5h17zm2.006-5c.242 0 .444.183.486.412L22 9.5a.5.5 0 01-.494.5H2.494a.5.5 0 010-1h19.012zM19.5 4c.245 0 .45.183.492.412L20 4.5c0 .276-.228.5-.5.5h-17a.505.505 0 01-.5-.5c0-.276.228-.5.5-.5h17z"></path></svg>';
    var svg_plys= '<svg version="1.1" width="22" height="22" viewBox="0 0 64 64" fill="currentColor" style="width: 45px; height: 45px;"><path d="M25.8,43.2L43.2,32L25.8,20.8V43.2z M32,57c-3.5,0-6.7-0.7-9.8-2s-5.7-3.1-7.9-5.3s-4-4.9-5.3-7.9c-1.3-3-2-6.3-2-9.8    s0.7-6.7,2-9.8s3.1-5.7,5.3-7.9s4.9-4,7.9-5.3s6.3-2,9.8-2s6.7,0.7,9.8,2s5.7,3.1,7.9,5.3s4,4.9,5.3,7.9s2,6.3,2,9.8s-0.7,6.7-2,9.8    c-1.3,3-3.1,5.7-5.3,7.9s-4.9,4-7.9,5.3S35.5,57,32,57z"></path></svg>';
    var svg_dons= '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" ><path d="M4 17v2a2 2 0 0 0 2 2h12a2 2 0 0 0 2 -2v-2"></path><path d="M7 11l5 5l5 -5"></path><path d="M12 4l0 12"></path></svg>';
    var svg_paus= '<svg version="1.1" width="22" height="22" viewBox="0 0 64 64" fill="currentColor" style="width: 45px; height: 45px;"><path d="M24.5,42h5V22h-5V42z M34.5,42h5V22h-5V42z M32,57c-3.5,0-6.7-0.7-9.8-2s-5.7-3.1-7.9-5.3s-4-4.9-5.3-7.9    c-1.3-3-2-6.3-2-9.8s0.7-6.7,2-9.8s3.1-5.7,5.3-7.9s4.9-4,7.9-5.3s6.3-2,9.8-2s6.7,0.7,9.8,2s5.7,3.1,7.9,5.3s4,4.9,5.3,7.9    s2,6.3,2,9.8s-0.7,6.7-2,9.8c-1.3,3-3.1,5.7-5.3,7.9s-4.9,4-7.9,5.3S35.5,57,32,57z"></path></svg>';
    var svg_bw10= '<svg fill="currentColor" width="22px" height="22px" viewBox="0 0 56 56"><path d="M 27.9999 54.4024 C 41.0546 54.4024 51.9063 43.5742 51.9063 30.4961 C 51.9063 18.9649 43.4687 9.1914 32.5234 7.0351 L 32.5234 3.7070 C 32.5234 2.0430 31.3749 1.5976 30.0858 2.5117 L 22.6093 7.7383 C 21.5546 8.4883 21.5312 9.6133 22.6093 10.3867 L 30.0624 15.6367 C 31.3749 16.5742 32.5234 16.1289 32.5234 14.4414 L 32.5234 11.0898 C 41.3827 13.1055 47.8983 21.0039 47.8983 30.4961 C 47.8983 41.5586 39.0390 50.4180 27.9999 50.4180 C 16.9374 50.4180 8.0546 41.5586 8.0780 30.4961 C 8.1014 23.8398 11.3358 17.9570 16.3280 14.3945 C 17.2890 13.6680 17.5936 12.5664 16.9843 11.5820 C 16.4218 10.6211 15.1327 10.3633 14.1014 11.1602 C 8.0546 15.5430 4.0937 22.6211 4.0937 30.4961 C 4.0937 43.5742 14.9218 54.4024 27.9999 54.4024 Z M 33.6483 40.3633 C 37.5390 40.3633 40.0936 36.6836 40.0936 31.0586 C 40.0936 25.3867 37.5390 21.6602 33.6483 21.6602 C 29.7577 21.6602 27.2030 25.3867 27.2030 31.0586 C 27.2030 36.6836 29.7577 40.3633 33.6483 40.3633 Z M 21.4374 40.0820 C 22.3514 40.0820 22.9374 39.4492 22.9374 38.4649 L 22.9374 23.7227 C 22.9374 22.5742 22.3280 21.8476 21.2733 21.8476 C 20.6405 21.8476 20.1952 22.0586 19.3514 22.6211 L 16.0936 24.8008 C 15.5780 25.1758 15.3202 25.5976 15.3202 26.1602 C 15.3202 26.9336 15.9296 27.5898 16.6796 27.5898 C 17.1249 27.5898 17.3358 27.4961 17.8046 27.1680 L 19.9843 25.5742 L 19.9843 38.4649 C 19.9843 39.4258 20.5702 40.0820 21.4374 40.0820 Z M 33.6483 37.5273 C 31.5858 37.5273 30.2499 35.0664 30.2499 31.0586 C 30.2499 26.9805 31.5624 24.4961 33.6483 24.4961 C 35.7577 24.4961 37.0234 26.9570 37.0234 31.0586 C 37.0234 35.0664 35.7343 37.5273 33.6483 37.5273 Z"/></svg>';
    var svg_fw10= '<svg fill="currentColor" width="22px" height="22px" viewBox="0 0 56 56"><path d="M 27.9999 54.4024 C 41.0546 54.4024 51.9063 43.5742 51.9063 30.4961 C 51.9063 22.6211 47.9219 15.5430 41.8983 11.1602 C 40.8671 10.3633 39.5780 10.6211 38.9921 11.5820 C 38.4062 12.5664 38.7109 13.6680 39.6483 14.3945 C 44.6405 17.9570 47.8983 23.8398 47.9219 30.4961 C 47.9454 41.5586 39.0390 50.4180 27.9999 50.4180 C 16.9374 50.4180 8.1014 41.5586 8.1014 30.4961 C 8.1014 21.0039 14.6171 13.1055 23.4765 11.0898 L 23.4765 14.4649 C 23.4765 16.1289 24.6249 16.5742 25.8905 15.6602 L 33.3905 10.4102 C 34.4452 9.6836 34.4687 8.5586 33.3905 7.7851 L 25.9140 2.5351 C 24.6249 1.5976 23.4765 2.0430 23.4765 3.7305 L 23.4765 7.0351 C 12.5077 9.1680 4.0937 18.9649 4.0937 30.4961 C 4.0937 43.5742 14.9218 54.4024 27.9999 54.4024 Z M 33.6718 40.3633 C 37.5624 40.3633 40.0936 36.6836 40.0936 31.0586 C 40.0936 25.3867 37.5624 21.6602 33.6718 21.6602 C 29.7812 21.6602 27.2265 25.3867 27.2265 31.0586 C 27.2265 36.6836 29.7812 40.3633 33.6718 40.3633 Z M 21.4374 40.0820 C 22.3514 40.0820 22.9609 39.4492 22.9609 38.4649 L 22.9609 23.7227 C 22.9609 22.5742 22.3280 21.8476 21.2733 21.8476 C 20.6405 21.8476 20.2187 22.0586 19.3514 22.6211 L 16.1171 24.8008 C 15.5780 25.1758 15.3436 25.5976 15.3436 26.1602 C 15.3436 26.9336 15.9530 27.5898 16.7030 27.5898 C 17.1249 27.5898 17.3593 27.4961 17.8280 27.1680 L 20.0077 25.5742 L 20.0077 38.4649 C 20.0077 39.4258 20.5702 40.0820 21.4374 40.0820 Z M 33.6718 37.5273 C 31.5858 37.5273 30.2733 35.0664 30.2733 31.0586 C 30.2733 26.9805 31.5624 24.4961 33.6718 24.4961 C 35.7577 24.4961 37.0234 26.9570 37.0234 31.0586 C 37.0234 35.0664 35.7343 37.5273 33.6718 37.5273 Z"/></svg>';

    var svg_prv = '<svg style="width:16px;height:16px" version="1.1" width="22" height="22" viewBox="0 0 64 64" fill="currentColor"><path d="M14.7,55.1V8.9H7v46.2H14.7z M57,55.1V8.9L22.4,32L57,55.1z"></path></svg>';
    var svg_nxt = '<svg style="width:16px;height:16px" version="1.1" width="22" height="22" viewBox="0 0 64 64" fill="currentColor"><path d="M49.3,55.1V8.9H57v46.2H49.3z M7,55.1V8.9L41.6,32L7,55.1z"></path></svg>';
    var svg_rep = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12v-3a3 3 0 0 1 3 -3h13m-3 -3l3 3l-3 3"></path><path d="M20 12v3a3 3 0 0 1 -3 3h-13m3 3l-3 -3l3 -3"></path></svg>';
    var svg_que = '<svg style="width:16px;height:16px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 6l16 0"></path><path d="M8 12l8 0"></path><path d="M6 18l12 0"></path></svg>';
    var svg_sub = '<svg style="width:16px;height:16px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M8 9h8"></path><path d="M8 13h6"></path><path d="M5 5h14a2 2 0 0 1 2 2v10a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-10a2 2 0 0 1 2 -2"></path></svg>';
    var svg_lyr = '<svg style="width:16px;height:16px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M9 18v-12l10 2v10"></path><path d="M9 15a3 3 0 1 1 -3 3"></path><path d="M19 17a3 3 0 1 1 -3 3"></path></svg>';
    var svg_bak = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12l14 0"></path><path d="M5 12l6 6"></path><path d="M5 12l6 -6"></path></svg>';
    var svg_fwd = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12l14 0"></path><path d="M13 18l6 -6"></path><path d="M13 6l6 6"></path></svg>';    var svg_cls = '<svg style="width:18px;height:18px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M18 6l-12 12"></path><path d="M6 6l12 12"></path></svg>';
    var svg_minz = '<svg version="1.1" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" transform="rotate(90)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 18l6-6-6-6"></path></svg>';
    var svg_dash = '<svg style="width:16px;height:16px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12l14 0"></path></svg>';
    var svg_playc = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3,12c0,5,4,9,9,9s9-4,9-9s-4-9-9-9S3,7,3,12"></path><path d="M10.5,15l5-3l-5-3V15z"></path></svg>';
    var svg_heart = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M19.5 12.572l-7.5 7.428l-7.5 -7.428a5 5 0 1 1 7.5 -6.566a5 5 0 1 1 7.5 6.572"></path></svg>';
    var svg_shf = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12v-3a3 3 0 0 1 3 -3h13m-3 -3l3 3l-3 3"></path><path d="M20 12v3a3 3 0 0 1 -3 3h-13m3 3l-3 -3l3 -3"></path></svg>';
    var svg_rpti = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M18 4l3 3l-3 3"></path><path d="M18 20l3 -3l-3 -3"></path><path d="M3 7h15"></path><path d="M3 17h15"></path></svg>';
    var svg_plus = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12a9 9 0 1 0 18 0a9 9 0 0 0 -18 0"></path><path d="M9 12h6"></path><path d="M12 9v6"></path></svg>';
    var svg_userp = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M7,7c0,2.2,1.8,4,4,4s4-1.8,4-4s-1.8-4-4-4S7,4.8,7,7"></path><path d="M5,21v-2c0-2.2,1.8-4,4-4h3"></path><path d="M14.8,18.5c0,1.4,1.2,2.6,2.6,2.6c1.4,0,2.6-1.2,2.6-2.6c0-1.4-1.2-2.6-2.6-2.6C16,15.9,14.8,17.1,14.8,18.5"></path><path d="M20,18.5V12"></path></svg>';
    var svg_list = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 6l16 0"></path><path d="M8 12l8 0"></path><path d="M6 18l12 0"></path></svg>';
    var svg_share2 = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M6 12m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0"></path><path d="M18 6m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0"></path><path d="M18 18m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0"></path><path d="M8.7 10.7l6.6 -3.4"></path><path d="M8.7 13.3l6.6 3.4"></path></svg>';
    var svg_tg = '<svg width="22" height="22" viewBox="0 0 192 192" xmlns="http://www.w3.org/2000/svg" fill="none" style="width:22px;height:22px" stroke="currentColor" stroke-linejoin="round" stroke-width="12"><path d="M23.073 88.132s65.458-26.782 88.16-36.212c8.702-3.772 38.215-15.843 38.215-15.843s13.621-5.28 12.486 7.544c-.379 5.281-3.406 23.764-6.433 43.756-4.54 28.291-9.459 59.221-9.459 59.221s-.756 8.676-7.188 10.185c-6.433 1.509-17.027-5.281-18.919-6.79-1.513-1.132-28.377-18.106-38.214-26.404-2.649-2.263-5.676-6.79.378-12.071 13.621-12.447 29.891-27.913 39.728-37.72 4.54-4.527 9.081-15.089-9.837-2.264-26.864 18.483-53.35 35.835-53.35 35.835s-6.053 3.772-17.404.377c-11.351-3.395-24.594-7.921-24.594-7.921s-9.08-5.659 6.433-11.693Z"></path></svg>';
    var svg_ig = '<svg style="width:22px;height:22px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path stroke="none" d="M0 0h24v24H0z" fill="none"></path><path d="M4 8a4 4 0 0 1 4 -4h8a4 4 0 0 1 4 4v8a4 4 0 0 1 -4 4h-8a4 4 0 0 1 -4 -4z"></path><path d="M9 12a3 3 0 1 0 6 0a3 3 0 0 0 -6 0"></path><path d="M16.5 7.5v.01"></path></svg>';

    var svg_srh2 = '<svg version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" style="width: 20px; height: 20px;"><path d="M10 10m-7 0a7 7 0 1 0 14 0a7 7 0 1 0 -14 0"></path><path d="M21 21l-6 -6"></path></svg>';
    
    var svg_cal = '<svg style="width:20px;height:20px" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="5" width="18" height="16" rx="2"></rect><path d="M16 3v4M8 3v4M3 10h18"></path><rect x="6" y="13" width="2" height="2" rx=".3"></rect><rect x="11" y="13" width="2" height="2" rx=".3"></rect><rect x="16" y="13" width="2" height="2" rx=".3"></rect></svg>';
    var svg_dur = '<svg style="width:20px;height:20px" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 6v6l3 3"></path><path d="M3.6 3.4V7h3.6"></path><path d="M3.8 7A10 10 0 1 1 2 13"></path></svg>';
    var svg_rpt = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12v-3a3 3 0 0 1 3 -3h13m-3 -3l3 3l-3 3"></path><path d="M20 12v3a3 3 0 0 1 -3 3h-13m3 3l-3 -3l3 -3"></path></svg>';
    var svg_rpt1= '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12v-3a3 3 0 0 1 3 -3h13m-3 -3l3 3l-3 3"></path><path d="M20 12v3a3 3 0 0 1 -3 3h-13m3 3l-3 -3l3 -3"></path><path d="M10.5 9.5l1.5 -1.5v8"></path></svg>';
    var svg_rpta= '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12v-3a3 3 0 0 1 3 -3h13m-3 -3l3 3l-3 3"></path><path d="M20 12v3a3 3 0 0 1 -3 3h-13m3 3l-3 -3l3 -3"></path><path d="M9.5 15l2.5 -6l2.5 6m-4 -2h3"></path></svg>';
    var svg_rptx= '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12v-3a3 3 0 0 1 3 -3h13m-3 -3l3 3l-3 3"></path><path d="M20 12v3a3 3 0 0 1 -3 3h-13m3 3l-3 -3l3 -3"></path><path d="M10 9.5l4 5m0 -5l-4 5"></path></svg>';
    var svg_shfx= '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M18 4l3 3l-3 3"></path><path d="M18 20l3 -3l-3 -3"></path><path d="M3 7h3a5 5 0 0 1 5 5a5 5 0 0 0 5 5h5"></path><path d="M21 7h-5a4.978 4.978 0 0 0 -3 1m-4 8a4.984 4.984 0 0 1 -3 1h-3"></path></svg>';
    var svg_shfo= '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M18 4l3 3l-3 3"></path><path d="M18 20l3 -3l-3 -3"></path><path d="M3 7h15"></path><path d="M3 17h15"></path></svg>';
    
    var svg_aup = '<svg version="1.1" width="22" height="22" viewBox="0 0 64 64" fill="currentColor" style="width:22px;height:22px"><path d="M57,45.6H7L32,6.3L57,45.6z"></path></svg>';
    var svg_adw = '<svg version="1.1" width="22" height="22" viewBox="0 0 64 64" fill="currentColor" style="width:22px;height:22px"><path d="M57,18.4H7L32,57.7L57,18.4z"></path></svg>';
    var svg_usr = '<svg version="1.1" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M8 7a4 4 0 1 0 8 0a4 4 0 0 0 -8 0"></path><path d="M6 21v-2a4 4 0 0 1 4 -4h4a4 4 0 0 1 4 4v2"></path></svg>';
    var svg_vdo = '<svg fill="currentColor" width="800px" height="800px" viewBox="0 0 1920 1920" ><path d="M0 240v1440h1500.536v-438.89L1920 1574.062V346.051L1500.536 678.89V240H0Zm109.779 109.779h1280.979v556.348l177.995-141.29 241.468-191.66v773.646l-241.468-191.549-177.995-141.29v556.236H109.778V349.78Z" fill-rule="evenodd"/></svg>';
    var svg_ado = '<svg fill="currentColor" width="800px" height="800px" viewBox="0 0 1920 1920 "><path d="M1129.432 113v1694.148H936.638l-451.773-451.773h-315.45C76.01 1355.375 0 1279.365 0 1185.96V734.187c0-93.404 76.01-169.414 169.415-169.414h315.45L936.638 113h192.794Zm-112.943 112.943h-33.093l-418.68 418.68v630.901l418.68 418.68h33.093V225.944Zm655.488 135.114C1831.904 521.097 1920 733.77 1920 960.107c0 226.226-88.096 438.898-248.023 598.938l-79.851-79.85c138.694-138.695 214.93-323.018 214.93-519.087 0-196.183-76.236-380.506-214.93-519.2Zm-239.112 239.745c95.663 97.018 148.294 224.644 148.294 359.272s-52.631 262.254-148.294 359.272l-80.529-79.286c74.769-75.785 115.88-175.175 115.88-279.986 0-104.811-41.111-204.201-115.88-279.986Zm-981.092 76.914H169.415c-31.06 0-56.472 25.3-56.472 56.471v451.773c0 31.172 25.412 56.472 56.472 56.472h282.358V677.716Z" fill-rule="evenodd"/>';
    var svg_pls = '<svg fill="currentColor" version="1.1" id="Layer_1" width="22px" height="22px" viewBox="0 0 70 70" enable-background="new 0 0 70 70" xml:space="preserve"><g><path d="M61.917,3.583h-53c-1.104,0-2.334,1.289-2.334,2.394v26c0,1.104,0.896,2,2,2s2-0.896,2-2V7.583h49v49H34.917		c-1.104,0-2,0.896-2,2s0.896,2,2,2h27c1.104,0,1.666-0.502,1.666-1.606v-53C63.583,4.872,63.021,3.583,61.917,3.583z"/>	<path d="M29.917,17.583h22c0.553,0,1-0.447,1-1s-0.447-1-1-1h-22c-0.553,0-1,0.447-1,1S29.364,17.583,29.917,17.583z"/>	<path d="M17.917,17.583h4c0.553,0,1-0.447,1-1s-0.447-1-1-1h-4c-0.553,0-1,0.447-1,1S17.364,17.583,17.917,17.583z"/>	<path d="M29.917,27.583h22c0.553,0,1-0.447,1-1s-0.447-1-1-1h-22c-0.553,0-1,0.447-1,1S29.364,27.583,29.917,27.583z"/>	<path d="M17.917,27.583h4c0.553,0,1-0.447,1-1s-0.447-1-1-1h-4c-0.553,0-1,0.447-1,1S17.364,27.583,17.917,27.583z"/>	<path d="M29.917,37.583h22c0.553,0,1-0.447,1-1s-0.447-1-1-1h-22c-0.553,0-1,0.447-1,1S29.364,37.583,29.917,37.583z"/>	<path d="M17.917,37.583h4c0.553,0,1-0.447,1-1s-0.447-1-1-1h-4c-0.553,0-1,0.447-1,1S17.364,37.583,17.917,37.583z"/>	<path d="M51.917,45.583h-17c-0.553,0-1,0.447-1,1s0.447,1,1,1h17c0.553,0,1-0.447,1-1S52.47,45.583,51.917,45.583z"/>	<path d="M30.865,50.583L9.813,38.458c-0.619-0.357-1.443-0.357-2.063,0s-1.167,1.018-1.167,1.732v24.25		c0,0.715,0.548,1.375,1.167,1.732c0.31,0.179,0.842,0.268,1.188,0.268s0.674-0.089,0.983-0.268l20.988-12.125		c0.619-0.357,0.984-1.018,0.984-1.732S31.484,50.94,30.865,50.583z M10.583,60.977V43.654l15,8.661L10.583,60.977z"/>	<path d="M20.934,53.147c0.171,0.113,0.363,0.168,0.554,0.168c0.323,0,0.641-0.156,0.833-0.445c0.307-0.46,0.183-1.08-0.277-1.387		l-6-4c-0.461-0.306-1.081-0.183-1.387,0.277c-0.307,0.46-0.183,1.08,0.277,1.387L20.934,53.147z"/></g></svg>';
    
    var svg_str = '<svg version="1.1" width="22" height="22" viewBox="0 0 60 60" fill="#ffffff" stroke-width="3" stroke="currentColor" ><path d="M55.818 21.578a1.002 1.002 0 00-.808-.681l-18.09-2.629-8.09-16.392a.998.998 0 00-1.792 0l-8.091 16.393-18.09 2.629a1.002 1.002 0 00-.555 1.705l13.091 12.76-3.091 18.018c-.064.375.09.754.397.978a.992.992 0 001.053.076l16.182-8.506 16.18 8.506a1 1 0 001.451-1.054l-3.09-18.017 13.091-12.761c.272-.267.37-.664.252-1.025z"></path></svg>';
    var svg_st2 = '<svg version="1.1" width="22" height="22" viewBox="0 0 60 60" fill="none" stroke-width="3" stroke="currentColor" ><path d="M55.818 21.578a1.002 1.002 0 00-.808-.681l-18.09-2.629-8.09-16.392a.998.998 0 00-1.792 0l-8.091 16.393-18.09 2.629a1.002 1.002 0 00-.555 1.705l13.091 12.76-3.091 18.018c-.064.375.09.754.397.978a.992.992 0 001.053.076l16.182-8.506 16.18 8.506a1 1 0 001.451-1.054l-3.09-18.017 13.091-12.761c.272-.267.37-.664.252-1.025z"></path></svg>';

    var svg_fav = '<svg version="1.1" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 6.2C5 5.07989 5 4.51984 5.21799 4.09202C5.40973 3.71569 5.71569 3.40973 6.09202 3.21799C6.51984 3 7.07989 3 8.2 3H15.8C16.9201 3 17.4802 3 17.908 3.21799C18.2843 3.40973 18.5903 3.71569 18.782 4.09202C19 4.51984 19 5.07989 19 6.2V21L12 16L5 21V6.2Z" /></svg>';
    var svg_fav2 = '<svg version="1.1" width="24" height="24" viewBox="0 0 24 24" fill="#ffffff" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 6.2C5 5.07989 5 4.51984 5.21799 4.09202C5.40973 3.71569 5.71569 3.40973 6.09202 3.21799C6.51984 3 7.07989 3 8.2 3H15.8C16.9201 3 17.4802 3 17.908 3.21799C18.2843 3.40973 18.5903 3.71569 18.782 4.09202C19 4.51984 19 5.07989 19 6.2V21L12 16L5 21V6.2Z" /></svg>';
 
    var svg_fav_m = '<svg version="1.1" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M5 6.2C5 5.07989 5 4.51984 5.21799 4.09202C5.40973 3.71569 5.71569 3.40973 6.09202 3.21799C6.51984 3 7.07989 3 8.2 3H15.8C16.9201 3 17.4802 3 17.908 3.21799C18.2843 3.40973 18.5903 3.71569 18.782 4.09202C19 4.51984 19 5.07989 19 6.2V21L12 16L5 21V6.2Z" /></svg>';
    var svg_fav2_m = '<svg version="1.1" width="24" height="24" viewBox="0 0 24 24" fill="#ffffff" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 15px; width: 20px; height: 20px;"><path d="M5 6.2C5 5.07989 5 4.51984 5.21799 4.09202C5.40973 3.71569 5.71569 3.40973 6.09202 3.21799C6.51984 3 7.07989 3 8.2 3H15.8C16.9201 3 17.4802 3 17.908 3.21799C18.2843 3.40973 18.5903 3.71569 18.782 4.09202C19 4.51984 19 5.07989 19 6.2V21L12 16L5 21V6.2Z" /></svg>';
 
 
    var svg_hrt = '<svg version="1.1" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path fill-rule="evenodd" clip-rule="evenodd" d="M12 6.00019C10.2006 3.90317 7.19377 3.2551 4.93923 5.17534C2.68468 7.09558 2.36727 10.3061 4.13778 12.5772C5.60984 14.4654 10.0648 18.4479 11.5249 19.7369C11.6882 19.8811 11.7699 19.9532 11.8652 19.9815C11.9483 20.0062 12.0393 20.0062 12.1225 19.9815C12.2178 19.9532 12.2994 19.8811 12.4628 19.7369C13.9229 18.4479 18.3778 14.4654 19.8499 12.5772C21.6204 10.3061 21.3417 7.07538 19.0484 5.17534C16.7551 3.2753 13.7994 3.90317 12 6.00019Z" /></svg>';
    var svg_hrt2 = '<svg version="1.1" width="24" height="24" viewBox="0 0 24 24" fill="#ffffff" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path fill-rule="evenodd" clip-rule="evenodd" d="M12 6.00019C10.2006 3.90317 7.19377 3.2551 4.93923 5.17534C2.68468 7.09558 2.36727 10.3061 4.13778 12.5772C5.60984 14.4654 10.0648 18.4479 11.5249 19.7369C11.6882 19.8811 11.7699 19.9532 11.8652 19.9815C11.9483 20.0062 12.0393 20.0062 12.1225 19.9815C12.2178 19.9532 12.2994 19.8811 12.4628 19.7369C13.9229 18.4479 18.3778 14.4654 19.8499 12.5772C21.6204 10.3061 21.3417 7.07538 19.0484 5.17534C16.7551 3.2753 13.7994 3.90317 12 6.00019Z" /></svg>';
    
    var svg_fsc = '<svg version="1.1" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"   style="width: 20px; height: 20px;"><path d="M4 9V4h5"></path><path d="M15 4h5v5"></path><path d="M20 15v5h-5"></path><path d="M9 20H4v-5"></path></svg>';
    var svg_off = '<svg xmlns="http://www.w3.org/2000/svg" width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 2v10"></path><path d="M7 4.8a9 9 0 1 0 10 0"></path></svg>';
    var PlyLst = [];
    var AduLst = [];
    var VdoLst = [];
    var SrcLst = [];

    var svg_ffi = '';
    var svg_tig = '<svg version="1.1" width="48" height="48" viewBox="0 0 48 48" enable-background="new 0 0 48 48"><path fill="#8CBCD6" d="M40,41H8c-2.2,0-4-1.8-4-4V11c0-2.2,1.8-4,4-4h32c2.2,0,4,1.8,4,4v26C44,39.2,42.2,41,40,41z"/><circle fill="#B3DDF5" cx="35" cy="16" r="3"/><polygon fill="#9AC9E3" points="20,16 9,32 31,32"/><polygon fill="#B3DDF5" points="31,22 23,32 39,32"/><circle fill="#F44336" cx="38" cy="38" r="10"/><g fill="#ffffff"><rect x="36.5" y="32" transform="matrix(-.707 .707 -.707 -.707 91.74 38)" width="3" height="12"/><rect x="36.5" y="32" transform="matrix(-.707 -.707 .707 -.707 38 91.74)" width="3" height="12"/></g></svg>';
    var PlyLst = [];
    var AudLst = [];
    var spn_lrg = OA(document.createElement("div"), {className: "spinner-large"});

    var TGAP = null;
    var TG = null;
    var TGID = '';
    var TGDV = false;
    
    const ITEM_TYPES = ['song', 'podcast', 'musicvideo', 'video', 'album', 'artist', 'playlist', 'live'];
    const PLAYABLE_TYPES = ['song', 'podcast', 'musicvideo', 'video'];
    const QUEUEABLE_TYPES = PLAYABLE_TYPES.concat(['live']);
    const FOLLOWABLE_TYPES = ['artist', 'album', 'playlist'];
    const HISTORY_MAX = 50;
    const HISTORY_FLUSH_N = 5;
    const HISTORY_FLUSH_MS = 60000;
    const SEARCH_MAX = 10;
    
    if (self.Telegram && self.Telegram.WebApp) {
        TGAP = self.Telegram.WebApp;
        TG = TGAP.initDataUnsafe;
        TGID = TGAP.initData;
        TGDV = TGAP.platform !== 'unknown';
    } 

    function mergeArtistRefs(existing, incoming) {
        const map = new Map();
    
        const add = (ref) => {
            if (ref == null) return;
    
            const id = typeof ref === 'object' ? ref.id : ref;
            if (id == null) return;
    
            const prev = map.get(id);
    
            if (!prev) {
                map.set(id, ref);
                return;
            }
    
            // آبجکت کامل بر id خالی اولویت دارد
            if (typeof prev !== 'object' && typeof ref === 'object') {
                map.set(id, ref);
                return;
            }
    
            if (typeof prev === 'object' && typeof ref === 'object') {
                map.set(id, Object.assign({}, prev, ref));
                return;
            }
    
            // prev آبجکت است و ref فقط id → prev می‌ماند
        };
    
        if (Array.isArray(existing)) existing.forEach(add);
        if (Array.isArray(incoming)) incoming.forEach(add);
    
        return [...map.values()];
    }
    
    function UARDB(type, ar) {
        if (!SN || !type || typeof type !== 'string' || !Array.isArray(ar)) {
            return [];
        }
    
        if (!SN[type] || typeof SN[type] !== 'object' || Array.isArray(SN[type])) {
            SN[type] = {};
        }
    
        const ids = [];
        const seen = new Set();
    
        for (const item of ar) {
            let itemId = null;
    
            if (item && typeof item === 'object' && item.id != null) {
                itemId = item.id;
            } else if (typeof item === 'string' || typeof item === 'number') {
                itemId = item;
            } else {
                continue;
            }
    
            if (!seen.has(itemId)) {
                seen.add(itemId);
                ids.push(itemId);
            }
    
            // فقط آبجکت کامل را ذخیره/merge کن
            if (item && typeof item === 'object' && item.id != null) {
                const prev = SN[type][itemId];
    
                if (!prev) {
                    // کپی سطحی تا بعداً assign روی منبع JSON اثر نگذارد (اختیاری ولی بهتر)
                    SN[type][itemId] = { ...item };
                    if (Array.isArray(item.artists)) {
                        SN[type][itemId].artists = mergeArtistRefs([], item.artists);
                    }
                } else {
                    const incomingArtists = item.artists;
                    const { artists: _drop, ...rest } = item;
    
                    Object.assign(prev, rest);
    
                    if (Array.isArray(incomingArtists)) {
                        prev.artists = mergeArtistRefs(prev.artists, incomingArtists);
                    }
                    // اگر incoming artists نداشت → artists قبلی دست‌نخورده می‌ماند
                }
            }
        }
    
        return ids;
    }

    // Live cards are kept in SN as the in-memory local database and in
    // localStorage as a lightweight metadata cache. Stream URLs are deliberately
    // excluded because they may expire; a card can be resolved again when opened.
    const LIVE_CACHE_KEY = 'ha_live_cache_v1';
    const LIVE_CACHE_LIMIT = 100;

    function SaveLiveCache() {
        try {
            const ids = Array.isArray(SN.latest_live) ? SN.latest_live.slice(0, LIVE_CACHE_LIMIT) : [];
            const items = [];

            for (const id of ids) {
                const item = SN.live && SN.live[id] ? SN.live[id] : null;
                if (!item || item.id == null) continue;

                const cached = { ...item };
                delete cached.sources;
                cached.full = false;
                items.push(cached);
            }

            localStorage.setItem(LIVE_CACHE_KEY, JSON.stringify({
                version: 1,
                savedAt: Date.now(),
                ids,
                items
            }));
        } catch (e) {
            console.warn('SaveLiveCache failed:', e && e.message ? e.message : e);
        }
    }

    function LoadLiveCache() {
        if (SN._liveCacheLoaded) return;
        SN._liveCacheLoaded = true;

        try {
            const raw = localStorage.getItem(LIVE_CACHE_KEY);
            if (!raw) return;

            const cache = JSON.parse(raw);
            if (!cache || cache.version !== 1 || !Array.isArray(cache.ids) || !Array.isArray(cache.items)) return;

            if (!SN.live || typeof SN.live !== 'object' || Array.isArray(SN.live)) SN.live = {};
            UARDB('live', cache.items);

            for (const item of cache.items) {
                if (item && item.id != null && SN.live[item.id] && !SN.live[item.id].full) {
                    SN.live[item.id].full = false;
                }
            }

            SN.latest_live = cache.ids.filter(id => !!(SN.live && SN.live[id]));
        } catch (e) {
            console.warn('LoadLiveCache failed:', e && e.message ? e.message : e);
        }
    }
    
    async function UART(Q) {
    
        let id = Q[1];
    
        if (!SN.artist || typeof SN.artist !== 'object' || Array.isArray(SN.artist)) {
            SN.artist = {};
        }
    
        // ---- حالت ۱: خود آبجکت کامل آمده (از داخل gjs صدا زده می‌شود) ----
        if (typeof id === 'object' && id !== null) {
            const found = id;
            id = found.id;
            found.full = true;
    
            if (Array.isArray(found.songs)) {
                found.songs = UARDB('song', found.songs);
            }
            if (Array.isArray(found.albums)) {
                found.albums = UARDB('album', found.albums);
            }
            if (Array.isArray(found.videos)) {
                found.videos = UARDB('video', found.videos);
            }
            if (Array.isArray(found.musicvideos)) {
                found.musicvideos = UARDB('musicvideo', found.musicvideos);
            }
            if (Array.isArray(found.podcasts)) {
                found.podcasts = UARDB('podcast', found.podcasts);
            }
    
            SN.artist[id] = found;
            return found;
        }
    
        // ---- حالت ۲: فقط id آمده ----
        if (SN.artist[id]?.full) {
            return SN.artist[id];
        }
    
        // اگر کامل نبود → از سرور بگیر
        try {
            await gjs(['artist', id]);
        } catch (err) {
            console.error('UART fetch error:', err);
            return null;
        }
    
        // حالا باید در SN موجود باشد
        return SN.artist[id] || null;
    }

    async function UPLS(Q) {
        let id = Q[1];
    
        if (!SN.playlist || typeof SN.playlist !== 'object' || Array.isArray(SN.playlist)) {
            SN.playlist = {};
        }
    
        // ---- آبجکت کامل (سرور یا لوکال از قبل ساخته‌شده) ----
        if (typeof id === 'object' && id !== null) {
            const found = { ...id };
            id = found.id;
            found.full = true;
            found.meta = found.meta && typeof found.meta === 'object' ? { ...found.meta } : {};
    
            const timeline = [];
            let ncs = 0, ncp = 0, ncm = 0, ncv = 0, ncl = 0;
    
            if (Array.isArray(found.songs)) {
                for (const item of found.songs) {
                    if (!item || item.id == null) continue;
                    if (Array.isArray(item.artists)) {
                        item.artists = UARDB('artist', item.artists);
                    }
                    const table = (item.meta && item.meta.type === 'podcast') ? 'podcast' : 'song';
                    UARDB(table, [item]);
                    if (table === 'podcast') ncp++; else ncs++;
                    timeline.push({
                        id: item.id,
                        type: table,
                        position: item.position != null ? item.position : timeline.length
                    });
                }
                delete found.songs;
            }
    
            if (Array.isArray(found.videos)) {
                for (const item of found.videos) {
                    if (!item || item.id == null) continue;
                    if (Array.isArray(item.artists)) {
                        item.artists = UARDB('artist', item.artists);
                    }
                    const table = (item.meta && item.meta.type === 'video') ? 'video' : 'musicvideo';
                    UARDB(table, [item]);
                    if (table === 'video') ncv++; else ncm++;
                    timeline.push({
                        id: item.id,
                        type: table,
                        position: item.position != null ? item.position : timeline.length
                    });
                }
                delete found.videos;
            }

            // Live Audio و Live Video هر دو با type=live ذخیره می‌شوند؛
            // media_type خود آیتم تفاوت صوتی/تصویری را مشخص می‌کند.
            if (Array.isArray(found.lives)) {
                for (const item of found.lives) {
                    if (!item || item.id == null) continue;
                    UARDB('live', [item]);
                    ncl++;
                    timeline.push({
                        id: item.id,
                        type: 'live',
                        position: item.position != null ? item.position : timeline.length
                    });
                }
                delete found.lives;
            }
    
            // اگر از قبل items داشت (لوکال)
            if (!timeline.length && Array.isArray(found.items)) {
                found.items.forEach((row, i) => {
                    timeline.push({
                        id: row.id,
                        type: row.type || 'song',
                        position: row.position != null ? row.position : i
                    });
                });
            }
    
            timeline.sort((a, b) => a.position - b.position);
            found.items = timeline;
    
            found.meta.nci = timeline.length;
            if (ncs > 0) found.meta.ncs = ncs;
            if (ncp > 0) found.meta.ncp = ncp;
            if (ncm > 0) found.meta.ncm = ncm;
            if (ncv > 0) found.meta.ncv = ncv;
            if (ncl > 0) found.meta.ncl = ncl;
            else delete found.meta.ncl;
    
            SN.playlist[id] = found;
            return found;
        }
    
        // ---- id عددی ----
        const numId = Number(id);
    
        // لوکال: 1 .. 99 → هرگز API
        if (Number.isFinite(numId) && numId >= 1 && numId <= LOCAL_PLAYLIST_MAX) {
            LoadProfile();
            if (SN.playlist[numId]) return SN.playlist[numId];
            return null;
        }
    
        if (SN.playlist[id]?.full) {
            return SN.playlist[id];
        }
    
        try {
            await gjs(['playlist', id]);
        } catch (err) {
            console.error('UPLS fetch error:', err);
            return null;
        }
    
        return SN.playlist[id] || null;
    }
    
    async function ULBM(Q) {
    
        let id = Q[1];
        if (!SN.album || typeof SN.album !== 'object' || Array.isArray(SN.album)) SN.album = {};

        if (typeof id === 'object' && id !== null) {
            
            const found = id;
            id = found.id;
            found.full = true;
            
            if (Array.isArray(found.songs)) {
                found.songs = UARDB('song', found.songs);
            }

            if (Array.isArray(found.artists)) {
                found.artists = UARDB('artist', found.artists);
            }

            SN.album[id] = found;

            return found;
        }

        if (SN.album[id]?.full) return SN.album[id];
        
        try {
            await gjs(['album', id]);
        } catch (err) {
            console.error('ULBM fetch error:', err);
            return null;
        }
        
        if (SN.album[id]) return SN.album[id];

        return null;
        
    }
    
    async function USNG(Q) {
    
        let id = Q[1];
    
        // اطمینان از وجود جداول
        if (!SN.song || typeof SN.song !== 'object' || Array.isArray(SN.song)) SN.song = {};
        if (!SN.podcast || typeof SN.podcast !== 'object' || Array.isArray(SN.podcast)) SN.podcast = {};
    
        // ---- حالت ۱: خود آبجکت کامل آمده (از داخل gjs صدا زده می‌شود) ----
        if (typeof id === 'object' && id !== null) {
            const found = id;
            id = found.id;
            found.full = true;
    
            if (Array.isArray(found.artists)) {
                found.artists = UARDB('artist', found.artists);
            }
            // song2video → مینی‌کارت‌ها در SN؛ آرایه‌ها فقط id
            {
                const mvIn = Array.isArray(found.musicvideos) ? found.musicvideos.slice() : [];
                const vvIn = Array.isArray(found.videos) ? found.videos.slice() : [];
                // سازگاری: اگر فقط videos با type مخلوط آمده
                const mv = [];
                const vv = [];
                vvIn.forEach((v) => {
                    if (!v || typeof v !== 'object') {
                        if (v != null) vv.push(v);
                        return;
                    }
                    const isV = v.type === 'video' || (v.meta && v.meta.type === 'video');
                    if (isV) vv.push(v);
                    else mv.push(v);
                });
                mvIn.forEach((v) => mv.push(v));
                found.musicvideos = UARDB('musicvideo', mv);
                found.videos = UARDB('video', vv);
            }
            if (Array.isArray(found.albums)) {
                found.albums = UARDB('album', found.albums);
            }
    
            const table = (found.meta?.type === 'podcast') ? 'podcast' : 'song';
            SN[table][id] = found;
            collectOwnersFromItem(found);
    
            return found;
        }
    
        // ---- حالت ۲: فقط id آمده ----
        // اول چک کن آیا کامل موجود است
        if (SN.song[id]?.full) return SN.song[id];
        if (SN.podcast[id]?.full) return SN.podcast[id];
    
        // اگر نبود → از سرور بگیر
        try {
            await gjs(['song', id]);          // gjs خودش USNG را با آبجکت صدا می‌زند
        } catch (err) {
            console.error('USNG fetch error:', err);
            return null;
        }
    
        // حالا باید در SN موجود باشد
        if (SN.song[id]) return SN.song[id];
        if (SN.podcast[id]) return SN.podcast[id];
    
        return null;
    }
    
    function UVID(Q, callback) {
    
        var found = null;
        var id = Q[1];
        var table = null;
    
        if (!SN.video || typeof SN.video !== 'object' || Array.isArray(SN.video)) {SN.video = {};}
        if (!SN.musicvideo || typeof SN.musicvideo !== 'object' || Array.isArray(SN.musicvideo)) {SN.musicvideo = {};}
    
        // Q[1] = Video/MusicVideo Object (داده‌ی کامل از API)
        if (typeof id === 'object' && id !== null) {
    
            found = id;
            id = found.id;
            found.full = true;
    
            if (found.artists && Array.isArray(found.artists)) {
                found.artists = UARDB('artist', found.artists);
            }
            // song2video از سمت ویدیو → آرایه songs
            if (Array.isArray(found.songs)) {
                found.songs = UARDB('song', found.songs);
            } else {
                found.songs = [];
            }
    
            table = (found.meta && found.meta.type === 'musicvideo') ? 'musicvideo' : 'video';
    
            var isUpdate = !!SN[table][id];
            SN[table][id] = found;
            collectOwnersFromItem(found);
    
            console.log((isUpdate ? "Updated: " : "Added: ") + table, id);
    
            if (callback) {callback(true, found);}
            return;
        }
    
        // Q[1] = Video/MusicVideo ID → اول توی هر دو جدول بگرد
        if (SN.video[id]) {
            table = 'video';
        } else if (SN.musicvideo[id]) {
            table = 'musicvideo';
        }
    
        if (table) {
            found = SN[table][id];
    
            if (found && found.full) {
                if (callback) {callback(true, found);}
                return;
            }
        }
    
        console.log(found ? "Found Without Full Data → API:" : "Not Found → API:", id);
    
        gjs(Q, function (success, jd) {
    
            if (!success || !jd || (!jd.video && !jd.musicvideo)) {
                if (callback) {callback(false, null);}
                return;
            }
    
            var resolvedTable = null;
            if (SN.video[id]) {
                resolvedTable = 'video';
            } else if (SN.musicvideo[id]) {
                resolvedTable = 'musicvideo';
            }
    
            if (!resolvedTable) {
                if (callback) {callback(false, null);}
                return;
            }
    
            found = SN[resolvedTable][id];
    
            if (!found) {
                if (callback) {callback(false, null);}
                return;
            }
    
            if (callback) {callback(true, found);}
        });
    }
    
    function UHOM(Q) {
        const ar = Q[1];
        const p  = Q[0][0];
        const q  = Q[0][1];
    
        if (!ar || !Array.isArray(ar)) return;
    
        // ---- song list (latest / top / ...) ----
        if (p === 'song') {
            if (!SN.song || typeof SN.song !== 'object') SN.song = {};
            if (!SN.podcast || typeof SN.podcast !== 'object') SN.podcast = {};
    
            SN[q + '_song'] = [];
    
            for (let i = 0; i < ar.length; i++) {
                const item = ar[i];
                if (!item || item.id == null) continue;
    
                if (Array.isArray(item.artists)) {
                    item.artists = UARDB('artist', item.artists);
                }
    
                SN[q + '_song'].push(item.id);
    
                const table = (item.meta && item.meta.type === 'podcast') ? 'podcast' : 'song';
                UARDB(table, [item]);
            }
        }
    
        // ---- video list (latest / top / ...) ----
        if (p === 'video') {
            if (!SN.video || typeof SN.video !== 'object') SN.video = {};
            if (!SN.musicvideo || typeof SN.musicvideo !== 'object') SN.musicvideo = {};
    
            SN[q + '_video'] = [];
    
            for (let i = 0; i < ar.length; i++) {
                const item = ar[i];
                if (!item || item.id == null) continue;
    
                if (Array.isArray(item.artists)) {
                    item.artists = UARDB('artist', item.artists);
                }
    
                SN[q + '_video'].push(item.id);
    
                const table = (item.meta && item.meta.type === 'video') ? 'video' : 'musicvideo';
                UARDB(table, [item]);
            }
        }
    
        // ---- artist list ----
        if (p === 'artist') {
            if (!SN.artist || typeof SN.artist !== 'object') SN.artist = {};
    
            SN[q + '_artist'] = [];
    
            for (let i = 0; i < ar.length; i++) {
                const item = ar[i];
                if (!item || item.id == null) continue;
    
                SN[q + '_artist'].push(item.id);
                UARDB('artist', [item]);
            }
        }
    
        // ---- album list (اگر بعداً album/latest داشتی) ----
        if (p === 'album') {
            if (!SN.album || typeof SN.album !== 'object') SN.album = {};
    
            SN[q + '_album'] = [];
    
            for (let i = 0; i < ar.length; i++) {
                const item = ar[i];
                if (!item || item.id == null) continue;
    
                if (Array.isArray(item.artists)) {
                    item.artists = UARDB('artist', item.artists);
                }
    
                SN[q + '_album'].push(item.id);
                UARDB('album', [item]);
            }
        }
        
        // ---- Live list ----
        if (p === 'live') {
            if (!SN.live || typeof SN.live !== 'object' || Array.isArray(SN.live)) SN.live = {};

            SN.latest_live = [];
            for (let i = 0; i < ar.length; i++) {
                const item = ar[i];
                if (!item || item.id == null) continue;

                UARDB('live', [item]);
                const liveItem = SN.live[item.id];
                if (liveItem) {
                    liveItem.full = true;
                    SN.latest_live.push(item.id);
                }
            }
            SaveLiveCache();
        }

        // ---- playlist list ----
        if (p === 'playlist') {
            if (!SN.playlist || typeof SN.playlist !== 'object') SN.playlist = {};
    
            SN[q + '_playlist'] = [];
    
            for (let i = 0; i < ar.length; i++) {
                const item = ar[i];
                if (!item || item.id == null) continue;
    
                if (Array.isArray(item.artists)) {
                    item.artists = UARDB('artist', item.artists);
                }
    
                SN[q + '_playlist'].push(item.id);
                UARDB('playlist', [item]);
            }
        }
    }

    function USRC(Q) {
        const q = Q[1];
    
        if (!SN.search || typeof SN.search !== 'object' || Array.isArray(SN.search)) {
            SN.search = {};
        }
    
        if (typeof q !== 'object' || q === null) {
            console.log('USRC: invalid search data:', q);
            return null;
        }
    
        const out = {
            q: q.q || '',
            artists: [],
            albums: [],
            songs: [],
            podcasts: [],
            musicvideos: [],
            videos: [],
            playlists: []
        };
    
        // artists
        if (Array.isArray(q.artists)) {
            out.artists = UARDB('artist', q.artists);
        }
    
        // albums
        if (Array.isArray(q.albums)) {
            out.albums = UARDB('album', q.albums);
        }
    
        // playlists
        if (Array.isArray(q.playlists)) {
            out.playlists = UARDB('playlist', q.playlists);
        }
    
        // songs → songs + podcasts
        if (Array.isArray(q.songs)) {
            for (const item of q.songs) {
                if (!item || item.id == null) continue;
    
                if (Array.isArray(item.artists)) {
                    item.artists = UARDB('artist', item.artists);
                }
    
                if (item.meta && item.meta.type === 'podcast') {
                    UARDB('podcast', [item]);
                    out.podcasts.push(item.id);
                } else {
                    UARDB('song', [item]);
                    out.songs.push(item.id);
                }
            }
        }
    
        // videos (از جدول video) → musicvideos + videos
        if (Array.isArray(q.videos)) {
            for (const item of q.videos) {
                if (!item || item.id == null) continue;
    
                if (Array.isArray(item.artists)) {
                    item.artists = UARDB('artist', item.artists);
                }
    
                if (item.meta && item.meta.type === 'video') {
                    UARDB('video', [item]);
                    out.videos.push(item.id);
                } else {
                    // پیش‌فرض: musicvideo
                    UARDB('musicvideo', [item]);
                    out.musicvideos.push(item.id);
                }
            }
        }
    
        SN.search = out;
        return SN.search;
    }

    function mergeResolvedItems(type, items) {
        if (!Array.isArray(items)) return;
    
        for (const item of items) {
            if (!item || item.id == null) continue;
    
            if (Array.isArray(item.artists)) {
                item.artists = UARDB('artist', item.artists);
            }
    
            if (type === 'song') {
                const table = (item.meta && item.meta.type === 'podcast') ? 'podcast' : 'song';
                UARDB(table, [item]);
            } else if (type === 'video') {
                const table = (item.meta && item.meta.type === 'video') ? 'video' : 'musicvideo';
                UARDB(table, [item]);
            } else if (type === 'album') {
                UARDB('album', [item]);
            } else if (type === 'artist') {
                UARDB('artist', [item]);
            } else if (type === 'live') {
                UARDB('live', [{ ...item, full: true }]);
            } else {
                UARDB(type, [item]);
            }
        }

        if (type === 'live') SaveLiveCache();
    }
    
    const gjs = async (U, options = null) => {
    
        if (!U || !Array.isArray(U) || U.length < 2) {
            throw new Error('Invalid request params');
        }
    
        const type = U[0];
        const action = U[1];
        let url = `${HP}${type}/${action}?_qjs=ep`;
    
        // query برای pagination بعدی
        if (options && typeof options === 'object' && !Array.isArray(options)) {
            const qs = new URLSearchParams();
            if (options.limit != null) qs.set('limit', String(options.limit));
            if (options.cursor) qs.set('cursor', String(options.cursor));
            const qstr = qs.toString();
            if (qstr) url += `&${qstr}`;
        }
    
        let response;
    
        if (action === 'resolve') {
            const ids = Array.isArray(options)
                ? options
                : (options && options.ids) ? options.ids : [];
    
            response = await fetch(url, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json; charset=UTF-8' },
                body: JSON.stringify({ ids })
            });
        } else {
            response = await fetch(url);
        }
    
        if (!response.ok) {
            throw new Error(`Response status: ${response.status}`);
        }
    
        const jd = await response.json();

        // API: { error: "not_found" } — در SN ذخیره نشود
        if (jd && typeof jd === 'object' && !Array.isArray(jd) && jd.error) {
            return jd;
        }
    
        // resolve → فقط SN، بدون UHOM
        if (action === 'resolve' && Array.isArray(jd)) {
            mergeResolvedItems(type, jd);
            return jd;
        }
    
        // جزئیات تکی
        if (jd && !Array.isArray(jd) && typeof jd === 'object') {
            if (jd.video) {
                UVID(['video', jd.video]);
            } else if (jd.musicvideo) {
                UVID(['video', jd.musicvideo]);
            } else if (jd.song) {
                USNG(['song', jd.song]);
            } else if (jd.podcast) {
                USNG(['song', jd.podcast]);
            } else if (jd.artist) {
                UART(['artist', jd.artist]);
            } else if (jd.album) {
                ULBM(['album', jd.album]);
            } else if (jd.playlist) {
                UPLS(['playlist', jd.playlist]);
            } else if (jd.live) {
                mergeResolvedItems('live', [jd.live]);
            } else if (jd.search) {
                USRC(['search', jd.search]);
            } else {
                UHOM([U, jd]);
            }
            return jd;
        }
    
        // لیست latest / top
        if (Array.isArray(jd)) {
            UHOM([U, jd]);
        }
    
        return jd;
    };
    
    async function EnsureItems(type, ids) {
        if (!Array.isArray(ids) || !ids.length) return [];
    
        // کلید اصلی در SN
        const snKey = (type === 'podcast') ? 'podcast'
                    : (type === 'musicvideo') ? 'musicvideo'
                    : (type === 'video') ? 'video'
                    : type;
    
        if (!SN[snKey] || typeof SN[snKey] !== 'object') {
            SN[snKey] = {};
        }
        // برای song/podcast و video/musicvideo جدول خواهر را هم آماده کن
        if (type === 'song' || type === 'podcast') {
            if (!SN.song || typeof SN.song !== 'object') SN.song = {};
            if (!SN.podcast || typeof SN.podcast !== 'object') SN.podcast = {};
        }
        if (type === 'video' || type === 'musicvideo') {
            if (!SN.video || typeof SN.video !== 'object') SN.video = {};
            if (!SN.musicvideo || typeof SN.musicvideo !== 'object') SN.musicvideo = {};
        }
        if (type === 'live' && (!SN.live || typeof SN.live !== 'object' || Array.isArray(SN.live))) {
            SN.live = {};
        }
    
        const isPresent = (id) => {
            if (type === 'song' || type === 'podcast') {
                return !!(SN.song?.[id] || SN.podcast?.[id]);
            }
            if (type === 'video' || type === 'musicvideo') {
                return !!(SN.video?.[id] || SN.musicvideo?.[id]);
            }
            if (type === 'live') {
                return !!(SN.live?.[id] && SN.live[id].full);
            }
            return !!(SN[snKey] && SN[snKey][id]);
        };
    
        const missing = ids.filter(id => !isPresent(id));
        if (!missing.length) {
            return ids.filter(isPresent);
        }
    
        try {
            if (type === 'song' || type === 'podcast') {
                await gjs(['song', 'resolve'], { ids: missing });
            } else if (type === 'album') {
                await gjs(['album', 'resolve'], { ids: missing });
            } else if (type === 'artist') {
                await gjs(['artist', 'resolve'], { ids: missing });
            } else if (type === 'video' || type === 'musicvideo') {
                await gjs(['video', 'resolve'], { ids: missing });
            } else if (type === 'live') {
                await gjs(['live', 'resolve'], { ids: missing });
            } else {
                console.warn('EnsureItems: resolve not ready for', type);
                return ids.filter(isPresent);
            }
        } catch (err) {
            console.warn('EnsureItems failed:', type, err.message);
        }
    
        return ids.filter(isPresent);
    }
    
    async function gja(q, _retried) {
        const url = `${HP}?_qjs=uac`;

        // قبل از درخواست مطمئن شو access داریم
        if (!SN.accessToken) {
            await EnsureAccessToken();
        }

        const headers = {
            'Content-Type': 'application/json; charset=UTF-8'
        };
    
        if (SN.accessToken) {
            headers['Authorization'] = `Bearer ${SN.accessToken}`;
        }
    
        const response = await fetch(url, {
            method: 'POST',
            headers,
            body: JSON.stringify({ q })
        });
    
        if (!response.ok) {
            throw new Error(`Response status: ${response.status}`);
        }
    
        const j = await response.json();
    
        if (j && j.error) {
            // یک‌بار رفرش سشن و retry
            if (!_retried && (j.error === 'unauthorized' || j.error === 'invalid_session')) {
                SN.accessToken = null;
                const ok = await EnsureAccessToken();
                if (ok) return gja(q, true);
            }
            throw new Error(j.error);
        }
    
        return j;
    }
    
    function gjl(q, callback) {

        var xhr = new XMLHttpRequest();
        var url = HP + '?_qjs=ual';
    
        xhr.open('POST', url, true);
        xhr.setRequestHeader('Content-Type', 'application/json; charset=UTF-8');
    
        if (SN.accessToken) {
            xhr.setRequestHeader('Authorization', 'Bearer ' + SN.accessToken);
        }
    
        xhr.onreadystatechange = function () {
            if (xhr.readyState !== 4) { return; }
        
            if (xhr.status >= 200 && xhr.status < 300) {
                try {
                    var j = JSON.parse(xhr.responseText);
                    if (j && j.error) {
                        if (callback) { callback(false, j); }
                        return;
                    }
                    if (callback) { callback(true, j); }
                } catch (error) {
                    console.error(error.message || error);
                    if (callback) { callback(false, null); }
                }
            } else {
                console.error('Response status: ' + xhr.status);
                if (callback) { callback(false, null); }
            }
        };
    
        xhr.onerror = function () {
            console.error('Network error');
            if (callback) { callback(false, null); }
        };
    
        xhr.send(JSON.stringify(q));
    }
    
    function LoadUserFromAPI(userId, callback) {

        gjl({ a: 'get_user', id_user: userId }, function (success, j) {
    
            if (!success || !j || !j.id_user) {
                SN.user = { loggedIn: false, id: null, name: null, fv: { sng: [], art: [], alb: [] }, playlists: [] };
                if (callback) { callback(false); }
                return;
            }
    
            SN.user = j;
            SN.user.id = j.id_user;
            SN.user.loggedIn = true;
    
            if (callback) { callback(true); }
        });
    }
    
    function GetOrCreateDeviceId() {
    
        var did = null;
        try {
            did = localStorage.getItem('did');
        } catch (e) {}
    
        if (!did) {
            did = GenerateRandomToken(32);
            try {
                localStorage.setItem('did', did);
            } catch (e) {}
        }
    
        return did;
    }
    
    function CheckLoginStatus(onUpdate) {
        const did = GetOrCreateDeviceId();
        let refreshToken = null;
        let cachedUser = null;
    
        try {
            refreshToken = localStorage.getItem('ha_rftk');
            const raw = localStorage.getItem('ha_user');
            if (raw) {
                cachedUser = JSON.parse(raw);
            }
        } catch (e) {}
    
        // نمایش فوری از کش (بدون انتظار شبکه)
        if (cachedUser && refreshToken) {
            SN.user = {
                id: cachedUser.id || null,
                name: cachedUser.name || '',
                first_name: cachedUser.first_name || '',
                last_name: cachedUser.last_name || '',
                email: cachedUser.email || '',
                tmb: cachedUser.tmb || (cachedUser.meta && cachedUser.meta.tmb) || null,
                join: cachedUser.join != null ? cachedUser.join : (cachedUser.meta && cachedUser.meta.join),
                meta: cachedUser.meta || null,
                loggedIn: true
            };
        } else {
            SN.user = { loggedIn: false };
        }
    
        // اگر توکن نیست، همان وضعیت را اعلام کن و تمام
        if (!refreshToken) {
            if (onUpdate) onUpdate();
            return;
        }
    
        // رفرش سشن از سرور
        gjl(
            {
                a: 'refresh_session',
                refresh_token: refreshToken,
                did: did
            },
            function (success, j) {
    
                // فقط وقتی سرور صریحاً سشن را باطل می‌کند لاگ‌اوت کن (نه خطای شبکه)
                const fatal = j && (j.error === 'invalid_session' || j.error === 'account_disabled' || j.error === 'missing_fields');
                if (!success || !j || j.error || !j.access_token) {
                    if (fatal) {
                        SN.user = { loggedIn: false };
                        SN.accessToken = null;
                        try {
                            localStorage.removeItem('ha_rftk');
                            localStorage.removeItem('ha_user');
                        } catch (e) {}
                    } else {
                        // شبکه/۵۰۰: کش لاگین را نگه دار؛ access ممکن است خالی بماند تا درخواست بعدی
                        console.warn('refresh_session failed', j && j.error ? j.error : 'network');
                    }
                    if (onUpdate) onUpdate();
                    return;
                }
    
                // موفق — پروفایل کامل از سرور (شامل meta.tmb / join)
                const newRefresh = j.refresh_token || refreshToken;
                SN.accessToken = j.access_token;
                PersistUserSession({
                    id: j.id_user || (SN.user && SN.user.id) || (cachedUser && cachedUser.id) || null,
                    name: j.user_name || (SN.user && SN.user.name) || (cachedUser && cachedUser.name) || '',
                    first_name: j.first_name || (SN.user && SN.user.first_name) || (cachedUser && cachedUser.first_name) || '',
                    last_name: j.last_name || (SN.user && SN.user.last_name) || (cachedUser && cachedUser.last_name) || '',
                    email: j.email || (SN.user && SN.user.email) || (cachedUser && cachedUser.email) || '',
                    act: typeof j.act !== 'undefined' ? j.act : (SN.user && SN.user.act),
                    meta: j.meta || (SN.user && SN.user.meta) || (cachedUser && cachedUser.meta) || null,
                    photo: j.photo || null,
                    devices: (SN.user && SN.user.devices) || []
                }, j.access_token, newRefresh);

                startHistoryFlushTimer();

                Promise.all([
                    Promise.resolve(SoftPullFavorites()),
                    SyncPlaylistsAfterLogin(),
                    SoftPullHistory()
                ]).then(() => {
                    maybeFlushHistory(true);
                    if (onUpdate) onUpdate();
                }).catch(() => {
                    if (onUpdate) onUpdate();
                });
                return;
            }
        );
    }
    
    function GenerateRandomToken(bytes) {
        var arr = new Uint8Array(bytes);
        if (window.crypto && window.crypto.getRandomValues) {
            window.crypto.getRandomValues(arr);
        } else {
            for (var i = 0; i < bytes; i++) { arr[i] = Math.floor(Math.random() * 256); }
        }
        var hex = '';
        for (var j = 0; j < arr.length; j++) { hex += ('0' + arr[j].toString(16)).slice(-2); }
        return hex;
    }
    
    function PersistUserSession(userData, accessToken, refreshToken) {
        const meta = userData.meta || userData.u_data || null;
        let tmb = userData.photo || userData.tmb || null;
        let join = userData.join || null;
        if (meta && typeof meta === 'object') {
            if (!tmb && meta.tmb) tmb = meta.tmb;
            if (!join && meta.join != null) join = meta.join;
        }
        SN.user = {
            id: userData.id || null,
            name: userData.name || '',
            first_name: userData.first_name || '',
            last_name: userData.last_name || '',
            email: userData.email || '',
            act: userData.act,
            photo: userData.photo || null,
            tmb: tmb,
            join: join,
            meta: meta,
            devices: Array.isArray(userData.devices) ? userData.devices : [],
            loggedIn: true
        };
        SN.accessToken = accessToken || SN.accessToken || null;
    
        try {
            localStorage.setItem('ha_user', JSON.stringify({
                id: SN.user.id,
                name: SN.user.name,
                first_name: SN.user.first_name,
                last_name: SN.user.last_name,
                email: SN.user.email,
                tmb: SN.user.tmb,
                join: SN.user.join,
                meta: SN.user.meta
            }));
            if (refreshToken && refreshToken !== 'undefined' && refreshToken !== 'null') {
                localStorage.setItem('ha_rftk', refreshToken);
            }
        } catch (e) {}
        
        startHistoryFlushTimer();
    }

    /**
     * برای gja (uac) حتماً Bearer لازم است.
     * بعد از رفرش صفحه ممکن است فقط ha_rftk باشد و accessToken خالی → Sync → Error
     */
    async function EnsureAccessToken() {
        if (SN.accessToken) return true;

        let refreshToken = null;
        try {
            refreshToken = localStorage.getItem('ha_rftk');
        } catch (e) {}
        if (!refreshToken) return false;

        const did = GetOrCreateDeviceId();
        return await new Promise(function (resolve) {
            gjl(
                { a: 'refresh_session', refresh_token: refreshToken, did: did },
                function (success, j) {
                    if (!success || !j || j.error || !j.access_token) {
                        resolve(false);
                        return;
                    }
                    PersistUserSession(
                        {
                            id: j.id_user || (SN.user && SN.user.id) || null,
                            name: j.user_name || (SN.user && SN.user.name) || '',
                            first_name: j.first_name || (SN.user && SN.user.first_name) || '',
                            last_name: j.last_name || (SN.user && SN.user.last_name) || '',
                            email: j.email || (SN.user && SN.user.email) || '',
                            act: typeof j.act !== 'undefined' ? j.act : (SN.user && SN.user.act),
                            meta: j.meta || (SN.user && SN.user.meta) || null,
                            photo: j.photo || null,
                            devices: (SN.user && SN.user.devices) || []
                        },
                        j.access_token,
                        j.refresh_token || refreshToken
                    );
                    resolve(true);
                }
            );
        });
    }

    /** تامب کاربر از meta.tmb / photo */
    function userThumbKey(u) {
        if (!u) return null;
        return u.tmb || u.photo || (u.meta && u.meta.tmb) || null;
    }

    /** خواندن فایل تصویر → data URL jpeg مربعی/کوچک برای آپلود پروفایل */
    /**
     * کراپ مربعی مرکز + ریسایز سمت کلاینت (بدون کار سرور)
     * هر نسبتی → مربع center-crop → JPEG تا maxSide
     */
    function readImageAsJpegDataUrl(file, maxSide, quality) {
        maxSide = maxSide || 400;
        quality = quality == null ? 0.85 : quality;
        return new Promise(function (resolve, reject) {
            const reader = new FileReader();
            reader.onerror = function () { reject(new Error('read_failed')); };
            reader.onload = function () {
                const src = reader.result;
                const im = new Image();
                im.onload = function () {
                    try {
                        const iw = im.naturalWidth || im.width;
                        const ih = im.naturalHeight || im.height;
                        if (!iw || !ih) {
                            resolve(src);
                            return;
                        }
                        // مرکز کراپ مربعی
                        const side = Math.min(iw, ih);
                        const sx = Math.floor((iw - side) / 2);
                        const sy = Math.floor((ih - side) / 2);
                        const out = Math.min(maxSide, side);
                        const canvas = document.createElement('canvas');
                        canvas.width = out;
                        canvas.height = out;
                        const ctx = canvas.getContext('2d');
                        // پس‌زمینه سفید برای PNG شفاف
                        ctx.fillStyle = '#ffffff';
                        ctx.fillRect(0, 0, out, out);
                        ctx.drawImage(im, sx, sy, side, side, 0, 0, out, out);
                        resolve(canvas.toDataURL('image/jpeg', quality));
                    } catch (e) {
                        resolve(src);
                    }
                };
                im.onerror = function () { reject(new Error('decode_failed')); };
                im.src = src;
            };
            reader.readAsDataURL(file);
        });
    }

    /** تاریخ join کاربر (unix یا ISO) — همان سبک toLocaleString اپ */
    function formatUserJoin(joinVal) {
        if (joinVal == null || joinVal === '') return '';
        let d;
        if (typeof joinVal === 'number' || /^\d+$/.test(String(joinVal))) {
            const n = Number(joinVal);
            d = new Date(n < 1e12 ? n * 1000 : n);
        } else {
            d = new Date(joinVal);
        }
        if (isNaN(d.getTime())) return '';
        return d.toLocaleString('en-us', {
            day: '2-digit',
            month: 'short',
            year: 'numeric'
        });
    }

    async function chp(u, callback) {

        if (u) {
            const stateObj = {Page: u, Url: u, pageTitle: ''};
            if (window.history && window.history.pushState) {
                window.history.pushState(stateObj, stateObj.Page, stateObj.Url);
            }
        }
    
        const LP = window.location.pathname;
        const LPS = LP.split("/");
        LPS[2] = LPS[2] ? LPS[2] : '';
        LPS[3] = LPS[3] ? LPS[3] : '';
        const QS = LPS[2] ? LPS[2] : '';
        
        // اگر max موبایل باز است → مینی
        if (MaxPly && MaxPly.classList.contains('translate-to-up')) {
            minimizeMaxToMini(); 
        }
        
        // ویدیو را از stage صفحه جدا کن، بعد محتوا را پاک کن
        beforePageClear();
        
        // Clear main content (بک‌دراپ شل می‌ماند)
        clearMainContent();
    
        const CHHD = (q, id) => {
    
            let thumb = '';
    
            if (q === 'a') {
    
                const artist = SN.artist ? SN.artist[id] : null;
    
                if (!artist) return;
    
                document.title =
                    artist.name +
                    (artist.name_fa ? ` | ${artist.name_fa}` : '');
    
                thumb = artist.meta && artist.meta.tmb
                    ? artist.meta.tmb
                    : '';
            }
    
            else if (q === 's') {
    
                const song = SN.song ? SN.song[id] : null;
    
                if (!song) return;
    
                // اسم اولین artist رو برای عنوان صفحه بگیر
                let artistName = '';
                let artistNameFa = '';
    
                if (
                    song.artists &&
                    Array.isArray(song.artists) &&
                    song.artists.length > 0
                ) {
    
                    const firstArtistId =
                        typeof song.artists[0] === 'object'
                            ? song.artists[0].id
                            : song.artists[0];
    
                    const firstArtist =
                        SN.artist ? SN.artist[firstArtistId] : null;
    
                    if (firstArtist) {
                        artistName = firstArtist.name || '';
                        artistNameFa = firstArtist.name_fa || '';
                    }
                }
    
                document.title =
                    song.name +
                    (artistName ? ` By ${artistName}` : '') +
                    (
                        song.name_fa
                            ? ` | آهنگ ${song.name_fa}${artistNameFa ? ` ${artistNameFa}` : ''}`
                            : ''
                    );
    
                thumb = song.meta && song.meta.tmb
                    ? song.meta.tmb
                    : '';
            }
    
            const oldLink = document.querySelector('link[as="image"]');
    
            if (oldLink && thumb) {
                oldLink.href = `${UT}${thumb}.jpg`;
                oldLink.as = 'image';
            }
        };
    
        const done = () => {
    
            const isDetailPage = /^\d+$/.test(LPS[2]);
    
            if (isDetailPage) {
    
                if (LPS[1] === 'artist') {
                    CHHD('a', LPS[2]);
    
                } else if (LPS[1] === 'song') {
                    CHHD('s', LPS[2]);
                }
            }
    
            if (callback) callback();
        };
    
        switch (LPS[1]) {
            
            case 'pair':
                try {
                    await CRPair(LPS[2] || '');
                } catch (e) {
                    console.error(e);
                }
                if (done) done();
                break;

            case 'verify':
            case 'verify-email':
                try {
                    await CRVerify(LPS[2] || '');
                } catch (e) {
                    console.error(e);
                }
                if (done) done();
                break;

            case 'link-email':
                try {
                    await CRVerify(LPS[2] || '', 'link');
                } catch (e) {
                    console.error(e);
                }
                if (done) done();
                break;

            case 'reset':
                try {
                    await CRReset(LPS[2] || '');
                } catch (e) {
                    console.error(e);
                }
                if (done) done();
                break;
    
            case 'search':
                CRSR(LPS[2], LPS[3], done);
                break;
    
            case 'setting':
                CRSA(LPS[2], LPS[3], done);
                break;
                
            case 'library':
                CRLP(LPS[2], LPS[3], done);
                break;

            case 'live':
                CRLV(LPS[2], LPS[3], done);
                break;
    
            default:
                CRHP(LPS[1], QS, done);
                break;
        }
    }

    function CRSA(q, a, callback) {
        q = (typeof q !== 'undefined' && q !== '') ? q : 'account';
        // audio/video map to Settings panel
        if (q === 'audio' || q === 'video' || q === 'devices') q = 'options';

        const wrap = OA(document.createElement('div'), { className: 'ha-settings-acc m-top-1' });
        MCNT.appendChild(wrap);

        const tabTypes = [
            { key: 'account',  label: 'Profile',   icon: typeof svg_usr !== 'undefined' ? svg_usr : '', render: RenderAccountTab },
            { key: 'history',  label: 'History',   icon: typeof svg_hist !== 'undefined' ? svg_hist : '', render: RenderHistoryTab },
            { key: 'favorite', label: 'Favorites', icon: typeof svg_fav !== 'undefined' ? svg_fav : '', render: RenderFavoriteTab },
            { key: 'playlist', label: 'Playlists', icon: typeof svg_pls !== 'undefined' ? svg_pls : '', render: RenderPlaylistTab },
            { key: 'options',  label: 'Settings',  icon: typeof svg_stg !== 'undefined' ? svg_stg : '', render: RenderSettingsBundleTab }
        ];

        tabTypes.forEach(function (type) {
            const det = OA(document.createElement('details'), {
                className: 'ha-settings-details'
            });
            if (type.key === q) det.open = true;

            const sum = document.createElement('summary');
            sum.className = 'ha-settings-summary';
            const ico = OA(document.createElement('span'), {
                className: 'ha-settings-sum-icon',
                innerHTML: type.icon || ''
            });
            const lab = OA(document.createElement('span'), {
                className: 'ha-settings-sum-label',
                innerHTML: type.label
            });
            sum.appendChild(ico);
            sum.appendChild(lab);

            const anim = OA(document.createElement('div'), { className: 'ha-settings-anim' });
            const body = OA(document.createElement('div'), { className: 'ha-settings-body' });
            anim.appendChild(body);

            // URL sync when toggled open
            det.addEventListener('toggle', function () {
                if (det.open) {
                    try {
                        const path = '/setting/' + type.key;
                        if (location.pathname !== path && typeof history !== 'undefined' && history.replaceState) {
                            history.replaceState(null, '', path);
                            if (typeof LPS !== 'undefined') {
                                // soft update path parts if present
                            }
                        }
                    } catch (e) {}
                }
            });

            det.appendChild(sum);
            det.appendChild(anim);
            wrap.appendChild(det);

            const oldMCNT = MCNT;
            MCNT = body;
            try {
                type.render(body);
            } catch (err) {
                console.error('settings render', type.key, err);
            }
            MCNT = oldMCNT;
        });

        ADE();
        if (callback) callback(true);
    }

    /** Settings tab: Audio + Video + Devices nested; Sync/Clear at end */
    function RenderSettingsBundleTab(pane) {
        const nest = OA(document.createElement('div'), { className: 'ha-settings-nested' });

        function nestPanel(key, label, icon, renderFn) {
            const det = OA(document.createElement('details'), { className: 'ha-settings-details' });
            const sum = document.createElement('summary');
            sum.className = 'ha-settings-summary';
            sum.appendChild(OA(document.createElement('span'), {
                className: 'ha-settings-sum-icon',
                innerHTML: icon || ''
            }));
            sum.appendChild(OA(document.createElement('span'), {
                className: 'ha-settings-sum-label',
                innerHTML: label
            }));
            const anim = OA(document.createElement('div'), { className: 'ha-settings-anim' });
            const body = OA(document.createElement('div'), { className: 'ha-settings-body' });
            anim.appendChild(body);
            det.appendChild(sum);
            det.appendChild(anim);
            nest.appendChild(det);
            const old = MCNT;
            MCNT = body;
            try { renderFn(body); } catch (e) { console.error(e); }
            MCNT = old;
        }

        nestPanel('audio', 'Audio', typeof svg_ado !== 'undefined' ? svg_ado : '', RenderAudioQualityTab);
        nestPanel('video', 'Video', typeof svg_vdo !== 'undefined' ? svg_vdo : '', RenderVideoQualityTab);
        nestPanel('devices', 'Devices', typeof svg_devices !== 'undefined' ? svg_devices : '', RenderDevicesTab);
        pane.appendChild(nest);

        const foot = OA(document.createElement('div'), { className: 'ha-settings-foot m-top-2' });
        const syncAllBtn = OA(document.createElement('div'), {
            className: 'btn btn-model-3',
            innerHTML: 'Sync all'
        });
        syncAllBtn.addEventListener('click', async () => {
            if (!SN.user || !SN.user.loggedIn) {
                syncAllBtn.innerHTML = 'Log in first';
                setTimeout(() => { syncAllBtn.innerHTML = 'Sync all'; }, 1000);
                return;
            }
            syncAllBtn.innerHTML = '...';
            const ok = await ManualSyncAll();
            syncAllBtn.innerHTML = ok ? 'Done' : 'Error';
            setTimeout(() => { syncAllBtn.innerHTML = 'Sync all'; }, 800);
        });
        const clearLocalBtn = OA(document.createElement('div'), {
            className: 'btn btn-model-3',
            innerHTML: 'Clear local data'
        });
        clearLocalBtn.addEventListener('click', () => {
            ResetLocalProfile();
            clearLocalBtn.innerHTML = 'Cleared';
            setTimeout(() => { clearLocalBtn.innerHTML = 'Clear local data'; }, 800);
        });
        foot.append(syncAllBtn, clearLocalBtn);
        pane.appendChild(foot);
    }

    function deviceIconFor(dev) {
        const t = String((dev && (dev.device_type || dev.device_label)) || '').toLowerCase();
        if (t.indexOf('tv') >= 0 || t.indexOf('smart') >= 0 || t.indexOf('webos') >= 0 || t.indexOf('tizen') >= 0) {
            return typeof svg_tv !== 'undefined' ? svg_tv : '';
        }
        if (t.indexOf('mobile') >= 0 || t.indexOf('android') >= 0 || t.indexOf('ios') >= 0 || t.indexOf('phone') >= 0) {
            return typeof svg_phone !== 'undefined' ? svg_phone : '';
        }
        // webapp / desktop default phone-like or devices
        if (t.indexOf('web') >= 0 || t.indexOf('desktop') >= 0 || t.indexOf('browser') >= 0) {
            return typeof svg_tv !== 'undefined' ? svg_tv : '';
        }
        return typeof svg_phone !== 'undefined' ? svg_phone : '';
    }

    function RenderDevicesTab(pane) {
        if (!SN.user || !SN.user.loggedIn) {
            pane.append(
                OA(document.createElement('div'), {
                    className: 'text2',
                    innerHTML: 'Log in to manage devices.'
                })
            );
            return;
        }
        const list = OA(document.createElement('div'), { className: 'devices-list ha-devices-list' });
        pane.append(list);
        renderDevicesList(list);
        refreshDevicesList(list);

        const actions = OA(document.createElement('div'), { className: 'ha-settings-foot' });
        const refreshDevBtn = OA(document.createElement('div'), {
            className: 'btn btn-model-3',
            innerHTML: 'Refresh devices'
        });
        refreshDevBtn.addEventListener('click', () => {
            refreshDevBtn.innerHTML = '...';
            refreshDevicesList(list, () => {
                refreshDevBtn.innerHTML = 'Refresh devices';
            });
        });
        const addDevBtn = OA(document.createElement('a'), {
            className: 'btn btn-model-1',
            innerHTML: 'Add a device',
            href: '/pair'
        });
        actions.append(refreshDevBtn, addDevBtn);
        pane.append(actions);
    }

    async function RenderAccountTab(pane) {
        const dcn = OA(document.createElement('div'), { className: 'user-content' });
        const dtl1 = OA(document.createElement('div'), { className: 'page-detail' });
        dcn.append(dtl1);
        pane.append(dcn);

        if (!SN.user || !SN.user.loggedIn) {
            const passSection = OA(document.createElement('div'), {
                className: 'login-section login-password-section'
            });
            RenderAuthForm(passSection, {
                mode: 'login',
                onSuccess: async function () {
                    RerenderAccountPane(pane);
                }
            });
            dtl1.append(passSection);
            return;
        }

        LoadProfile();

        const viewRoot = OA(document.createElement('div'), { className: 'ha-profile-view' });
        const editRoot = OA(document.createElement('div'), { className: 'ha-profile-edit is-hidden' });
        const passRoot = OA(document.createElement('div'), { className: 'ha-profile-pass is-hidden' });
        dtl1.append(viewRoot, editRoot, passRoot);

        function showOnly(which) {
            viewRoot.classList.toggle('is-hidden', which !== 'view');
            editRoot.classList.toggle('is-hidden', which !== 'edit');
            passRoot.classList.toggle('is-hidden', which !== 'pass');
        }

        const displayName =
            [SN.user.first_name, SN.user.last_name].filter(Boolean).join(' ') ||
            SN.user.name ||
            'Account';
        const photo = userThumbKey(SN.user);
        const hasEmail = !!(SN.user.email && String(SN.user.email).trim());
        const joinText = formatUserJoin(
            SN.user.join != null ? SN.user.join : (SN.user.meta && SN.user.meta.join)
        );

        // ---- VIEW (بدون قلم روی آواتار) ----
        const head = OA(document.createElement('div'), { className: 'ha-profile-head' });
        const avWrap = OA(document.createElement('div'), { className: 'ha-profile-avatar' });
        const art = OA(document.createElement('div'), { className: 'artwork ratio ratio-1x1 rounded-circle' });
        art.append(OA(document.createElement('span'), {
            className: 'placeholder rounded-circle',
            innerHTML: typeof svg_usr !== 'undefined' ? svg_usr : ''
        }));
        if (photo) {
            const src = String(photo).indexOf('http') === 0
                ? photo
                : (UT + photo + (String(photo).indexOf('.') >= 0 ? '' : '.jpg'));
            art.append(OA(document.createElement('img'), { className: 'rounded-circle', src: src }));
        }
        avWrap.append(art);
        // دکمه ادیت: پایین‌راست آواتار (نه کنار ID)
        const editBtn = OA(document.createElement('div'), {
            className: 'ha-profile-avatar-edit',
            title: 'Edit profile',
            innerHTML: typeof svg_edit !== 'undefined' ? svg_edit : '✎'
        });
        editBtn.addEventListener('click', () => showOnly('edit'));
        avWrap.append(editBtn);

        const info = OA(document.createElement('div'), { className: 'ha-profile-info' });
        info.append(OA(document.createElement('div'), {
            className: 'setting-title',
            innerHTML: displayName
        }));
        if (SN.user.name) {
            info.append(OA(document.createElement('div'), {
                className: 'setting-subtitle',
                innerHTML: '@' + SN.user.name
            }));
        }
        if (hasEmail) {
            info.append(OA(document.createElement('div'), {
                className: 'setting-subtitle',
                innerHTML: String(SN.user.email).trim()
            }));
        }
        const idRow = OA(document.createElement('div'), { className: 'ha-profile-id-row' });
        idRow.append(OA(document.createElement('div'), {
            className: 'ha-profile-id',
            innerHTML: 'ID: ' + (SN.user.id != null ? SN.user.id : '—')
        }));
        info.append(idRow);
        if (joinText) {
            info.append(OA(document.createElement('div'), {
                className: 'setting-subtitle',
                innerHTML: joinText
            }));
        }
        head.append(avWrap, info);
        viewRoot.append(head);

        const accountActions = OA(document.createElement('div'), { className: 'account-actions m-top-1' });
        const logoutBtn = OA(document.createElement('div'), {
            className: 'btn btn-model-3',
            innerHTML: 'Log out'
        });
        logoutBtn.addEventListener('click', () => {
            LogoutUser();
            RerenderAccountPane(pane);
        });
        const changePassBtn = OA(document.createElement('div'), {
            className: 'btn btn-model-3',
            innerHTML: 'Change password'
        });
        changePassBtn.addEventListener('click', () => showOnly('pass'));
        accountActions.append(logoutBtn, changePassBtn);
        viewRoot.append(accountActions);

        // ---- CHANGE PASSWORD ----
        const passForm = OA(document.createElement('div'), { className: 'auth-form ha-profile-panel' });
        passForm.append(OA(document.createElement('div'), {
            className: 'setting-title',
            innerHTML: 'Change password'
        }));
        const passErr = OA(document.createElement('div'), { className: 'login-error', style: 'display:none' });
        const passOk = OA(document.createElement('div'), { className: 'login-ok', style: 'display:none' });
        const oldIn = OA(document.createElement('input'), {
            className: 'input focusable', type: 'password', placeholder: 'Current password', maxlength: 100
        });
        const newIn = OA(document.createElement('input'), {
            className: 'input focusable', type: 'password', placeholder: 'New password', maxlength: 100
        });
        const new2In = OA(document.createElement('input'), {
            className: 'input focusable', type: 'password', placeholder: 'Confirm new password', maxlength: 100
        });
        const passActions = OA(document.createElement('div'), { className: 'ha-profile-form-actions' });
        const passSubmit = OA(document.createElement('div'), {
            className: 'btn btn-model-1', innerHTML: 'Change'
        });
        const passCancel = OA(document.createElement('div'), {
            className: 'btn btn-model-3', innerHTML: 'Cancel'
        });
        passCancel.addEventListener('click', () => {
            passErr.style.display = 'none';
            passOk.style.display = 'none';
            oldIn.value = newIn.value = new2In.value = '';
            showOnly('view');
        });
        passSubmit.addEventListener('click', async () => {
            passErr.style.display = 'none';
            passOk.style.display = 'none';
            const o = oldIn.value;
            const n = newIn.value;
            const n2 = new2In.value;
            if (!o || !n) {
                passErr.innerHTML = 'Fill all password fields';
                passErr.style.display = 'block';
                return;
            }
            if (n.length < 6) {
                passErr.innerHTML = 'New password must be at least 6 characters';
                passErr.style.display = 'block';
                return;
            }
            if (n !== n2) {
                passErr.innerHTML = 'New passwords do not match';
                passErr.style.display = 'block';
                return;
            }
            passSubmit.innerHTML = '...';
            const j = await gja({ a: 'change_password', old_password: o, new_password: n });
            passSubmit.innerHTML = 'Change';
            if (!j || j.error) {
                const err = (j && j.error) || 'error';
                if (err === 'wrong_password') passErr.innerHTML = 'Current password is wrong';
                else if (err === 'unauthorized') passErr.innerHTML = 'Session expired. Log in again.';
                else if (err === 'rate_limited') passErr.innerHTML = 'Too many attempts. Try later.';
                else if (err === 'password_too_short') passErr.innerHTML = 'New password must be at least 6 characters';
                else passErr.innerHTML = String(err);
                passErr.style.display = 'block';
                return;
            }
            passOk.innerHTML = 'Password updated';
            passOk.style.display = 'block';
            oldIn.value = newIn.value = new2In.value = '';
            setTimeout(() => showOnly('view'), 900);
        });
        passActions.append(passSubmit, passCancel);
        passForm.append(passErr, passOk, wrapPasswordInput(oldIn), wrapPasswordInput(newIn), wrapPasswordInput(new2In), passActions);
        passRoot.append(passForm);

        // ---- EDIT PROFILE (UI) ----
        const editForm = OA(document.createElement('div'), { className: 'auth-form ha-profile-panel' });
        editForm.append(OA(document.createElement('div'), {
            className: 'setting-title',
            innerHTML: 'Edit profile'
        }));
        const editErr = OA(document.createElement('div'), { className: 'login-error', style: 'display:none' });
        const editOk = OA(document.createElement('div'), { className: 'login-ok', style: 'display:none' });

        // آواتار + قلم فقط اینجا
        const thumbRow = OA(document.createElement('div'), { className: 'ha-profile-head' });
        const thumbAv = OA(document.createElement('div'), { className: 'ha-profile-avatar' });
        const thumbArt = OA(document.createElement('div'), { className: 'artwork ratio ratio-1x1 rounded-circle' });
        thumbArt.append(OA(document.createElement('span'), {
            className: 'placeholder rounded-circle',
            innerHTML: typeof svg_usr !== 'undefined' ? svg_usr : ''
        }));
        if (photo) {
            const src = String(photo).indexOf('http') === 0
                ? photo
                : (UT + photo + (String(photo).indexOf('.') >= 0 ? '' : '.jpg'));
            thumbArt.append(OA(document.createElement('img'), { className: 'rounded-circle', src: src }));
        }
        thumbAv.append(thumbArt);
        const fileIn = OA(document.createElement('input'), {
            type: 'file', accept: 'image/*', style: 'display:none'
        });
        const pickBtn = OA(document.createElement('div'), {
            className: 'ha-profile-avatar-edit',
            title: 'Choose photo',
            innerHTML: typeof svg_edit !== 'undefined' ? svg_edit : '✎'
        });
        pickBtn.addEventListener('click', () => fileIn.click());
        fileIn.addEventListener('change', async () => {
            const f = fileIn.files && fileIn.files[0];
            if (!f) return;
            editErr.style.display = 'none';
            editOk.style.display = 'none';
            if (!/^image\//.test(f.type || '')) {
                editErr.innerHTML = 'Choose an image file';
                editErr.style.display = 'block';
                return;
            }
            let img = thumbArt.querySelector('img');
            if (!img) {
                img = OA(document.createElement('img'), { className: 'rounded-circle' });
                thumbArt.append(img);
            }
            // پیش‌نمایش موقت تا کراپ تمام شود
            img.src = URL.createObjectURL(f);

            try {
                editOk.innerHTML = 'Uploading…';
                editOk.style.display = 'block';
                const tokOk = await EnsureAccessToken();
                if (!tokOk && !SN.accessToken) {
                    editErr.innerHTML = 'Session expired. Log in again.';
                    editErr.style.display = 'block';
                    editOk.style.display = 'none';
                    return;
                }
                // کراپ مربعی + JPEG فقط سمت کلاینت
                const dataUrl = await readImageAsJpegDataUrl(f, 400, 0.85);
                if (dataUrl && dataUrl.indexOf('data:image') === 0) {
                    img.src = dataUrl; // پیش‌نمایش همان مربعی که آپلود می‌شود
                }
                let blob = f;
                if (dataUrl && dataUrl.indexOf('data:image') === 0) {
                    const res = await fetch(dataUrl);
                    blob = await res.blob();
                }
                const fd = new FormData();
                fd.append('a', 'upload_profile_photo');
                fd.append('image', blob, 'avatar.jpg');

                async function postPhoto(token) {
                    const headers = {};
                    if (token) headers['Authorization'] = 'Bearer ' + token;
                    const response = await fetch(HP + '?_qjs=uac', {
                        method: 'POST',
                        headers: headers,
                        body: fd
                    });
                    if (!response.ok) {
                        throw new Error('Response status: ' + response.status);
                    }
                    return await response.json();
                }

                let j = await postPhoto(SN.accessToken);
                if (j && (j.error === 'unauthorized' || j.error === 'invalid_session')) {
                    SN.accessToken = null;
                    const ok2 = await EnsureAccessToken();
                    if (!ok2) throw new Error(j.error);
                    j = await postPhoto(SN.accessToken);
                }
                if (j && j.error) {
                    throw new Error(j.error + (j.detail ? (': ' + j.detail) : ''));
                }
                const tmb = (j && (j.tmb || j.photo)) || null;
                if (tmb) {
                    SN.user.tmb = tmb;
                    SN.user.photo = tmb;
                    if (!SN.user.meta || typeof SN.user.meta !== 'object') SN.user.meta = {};
                    SN.user.meta.tmb = tmb;
                    try {
                        const raw = localStorage.getItem('ha_user');
                        const cached = raw ? JSON.parse(raw) : {};
                        cached.tmb = tmb;
                        cached.meta = Object.assign({}, cached.meta || {}, { tmb: tmb });
                        localStorage.setItem('ha_user', JSON.stringify(cached));
                    } catch (e) {}
                    img.src = UT + tmb + (String(tmb).indexOf('.') >= 0 ? '' : '.jpg') + '?t=' + Date.now();
                }
                editOk.innerHTML = 'Photo updated';
                editOk.style.display = 'block';
            } catch (err) {
                const msg = (err && err.message) ? String(err.message) : 'upload_failed';
                console.warn('profile photo upload:', msg);
                if (msg.indexOf('image_too_large') >= 0) editErr.innerHTML = 'Image is too large';
                else if (msg.indexOf('unauthorized') >= 0 || msg.indexOf('invalid_session') >= 0) editErr.innerHTML = 'Session expired. Log in again.';
                else if (msg.indexOf('rate_limited') >= 0) editErr.innerHTML = 'Too many uploads. Try later.';
                else if (msg.indexOf('ingest_failed') >= 0) editErr.innerHTML = 'Could not save image on server';
                else if (msg.indexOf('invalid_image') >= 0) editErr.innerHTML = 'Invalid image format';
                else editErr.innerHTML = 'Upload failed: ' + msg;
                editErr.style.display = 'block';
                editOk.style.display = 'none';
            }
        });
        thumbAv.append(pickBtn, fileIn);
        thumbRow.append(thumbAv, OA(document.createElement('div'), {
            className: 'setting-subtitle',
            innerHTML: 'Profile photo'
        }));
        editForm.append(thumbRow);

        const nameIn = OA(document.createElement('input'), {
            className: 'input focusable', type: 'text', placeholder: 'Username',
            maxlength: 40, value: SN.user.name || ''
        });
        const fnIn = OA(document.createElement('input'), {
            className: 'input focusable', type: 'text', placeholder: 'First name',
            maxlength: 60, value: SN.user.first_name || ''
        });
        const lnIn = OA(document.createElement('input'), {
            className: 'input focusable', type: 'text', placeholder: 'Last name',
            maxlength: 60, value: SN.user.last_name || ''
        });
        editForm.append(editErr, editOk, nameIn, fnIn, lnIn);

        // ایمیل: دارد → نمایش + Change email | ندارد → input ورود
        let emailIn = null;
        if (hasEmail) {
            const emailRow = OA(document.createElement('div'), {
                className: 'ha-profile-email-row'
            });
            emailRow.append(OA(document.createElement('div'), {
                className: 'setting-subtitle ha-profile-email-text',
                innerHTML: 'Email: ' + String(SN.user.email).trim()
            }));
            const changeEmailBtn = OA(document.createElement('div'), {
                className: 'btn btn-model-3',
                innerHTML: 'Change email'
            });
            const changeBox = OA(document.createElement('div'), {
                className: 'ha-email-change-box',
                style: 'display:none;width:100%;margin-top:8px'
            });
            const newEmailIn = OA(document.createElement('input'), {
                className: 'input focusable',
                type: 'email',
                placeholder: 'New email address',
                maxlength: 120
            });
            const sendEmailBtn = OA(document.createElement('div'), {
                className: 'btn btn-model-1',
                style: 'margin-top:8px',
                innerHTML: 'Send verification link'
            });
            const cancelEmailBtn = OA(document.createElement('div'), {
                className: 'btn btn-model-3',
                style: 'margin-top:8px;margin-left:8px',
                innerHTML: 'Cancel'
            });
            const emailBtnRow = OA(document.createElement('div'), {
                className: 'ha-settings-foot-row',
                style: 'margin-top:0'
            });
            emailBtnRow.append(sendEmailBtn, cancelEmailBtn);
            changeBox.append(newEmailIn, emailBtnRow);

            changeEmailBtn.addEventListener('click', () => {
                editErr.style.display = 'none';
                editOk.style.display = 'none';
                changeBox.style.display = 'block';
                changeEmailBtn.style.display = 'none';
                try { newEmailIn.focus(); } catch (e) {}
            });
            cancelEmailBtn.addEventListener('click', () => {
                changeBox.style.display = 'none';
                changeEmailBtn.style.display = '';
                newEmailIn.value = '';
                editErr.style.display = 'none';
            });
            sendEmailBtn.addEventListener('click', async () => {
                editErr.style.display = 'none';
                editOk.style.display = 'none';
                const em = (newEmailIn.value || '').trim().toLowerCase();
                if (!em || em.indexOf('@') < 1) {
                    editErr.innerHTML = 'Enter a valid email';
                    editErr.style.display = 'block';
                    return;
                }
                if (em === String(SN.user.email || '').trim().toLowerCase()) {
                    editErr.innerHTML = 'This is already your email';
                    editErr.style.display = 'block';
                    return;
                }
                sendEmailBtn.innerHTML = '...';
                try {
                    const j = await gja({ a: 'request_email_change', email: em });
                    sendEmailBtn.innerHTML = 'Send verification link';
                    if (!j || j.error) {
                        const err = (j && j.error) || 'error';
                        if (err === 'invalid_email') editErr.innerHTML = 'Invalid email';
                        else if (err === 'rate_limited') editErr.innerHTML = 'Too many attempts. Try later.';
                        else if (err === 'unauthorized') editErr.innerHTML = 'Session expired. Log in again.';
                        else if (err === 'email_unavailable') editErr.innerHTML = 'This email cannot be used.';
                        else editErr.innerHTML = String(err);
                        editErr.style.display = 'block';
                        return;
                    }
                    const st = j.email_status || '';
                    if (st === 'unchanged') {
                        editOk.innerHTML = 'This is already your email';
                    } else if (st === 'claim_sent') {
                        editOk.innerHTML = j.message || 'This email is registered. Check the inbox to link accounts.';
                    } else if (st === 'unavailable') {
                        editErr.innerHTML = 'This email cannot be used.';
                        editErr.style.display = 'block';
                        return;
                    } else {
                        editOk.innerHTML = j.message || ('Check your inbox at ' + em + ' to confirm the new address.');
                        if (j.mail_sent === false) {
                            editOk.innerHTML += ' (Mail may be delayed.)';
                        }
                    }
                    editOk.style.display = 'block';
                    changeBox.style.display = 'none';
                    changeEmailBtn.style.display = '';
                    newEmailIn.value = '';
                } catch (err) {
                    sendEmailBtn.innerHTML = 'Send verification link';
                    const msg = (err && err.message) ? String(err.message) : 'error';
                    if (msg === 'unauthorized' || msg === 'invalid_session') {
                        editErr.innerHTML = 'Session expired. Log in again.';
                    } else if (msg === 'rate_limited') {
                        editErr.innerHTML = 'Too many attempts. Try later.';
                    } else {
                        editErr.innerHTML = 'Could not send: ' + msg;
                    }
                    editErr.style.display = 'block';
                }
            });

            emailRow.append(changeEmailBtn);
            editForm.append(emailRow, changeBox);
        } else {
            emailIn = OA(document.createElement('input'), {
                className: 'input focusable',
                type: 'email',
                placeholder: 'Email',
                maxlength: 120
            });
            editForm.append(emailIn);
            editForm.append(OA(document.createElement('div'), {
                className: 'setting-subtitle',
                style: 'margin-top:4px',
                innerHTML: 'Add an email to enable recovery and linking.'
            }));
        }

        const formActions = OA(document.createElement('div'), { className: 'ha-profile-form-actions' });
        const cancelEdit = OA(document.createElement('div'), {
            className: 'btn btn-model-3', innerHTML: 'Cancel'
        });
        const saveEdit = OA(document.createElement('div'), {
            className: 'btn btn-model-1', innerHTML: 'Save'
        });
        const deleteBtn = OA(document.createElement('div'), {
            className: 'btn btn-model-3 btn-danger', innerHTML: 'Delete account'
        });
        cancelEdit.addEventListener('click', () => {
            editErr.style.display = 'none';
            editOk.style.display = 'none';
            showOnly('view');
        });
        saveEdit.addEventListener('click', async () => {
            editErr.style.display = 'none';
            editOk.style.display = 'none';
            const payload = {
                a: 'update_profile',
                username: (nameIn.value || '').trim(),
                first_name: (fnIn.value || '').trim(),
                last_name: (lnIn.value || '').trim()
            };
            if (emailIn) {
                const em = (emailIn.value || '').trim().toLowerCase();
                if (em && em.indexOf('@') < 1) {
                    editErr.innerHTML = 'Enter a valid email';
                    editErr.style.display = 'block';
                    return;
                }
                if (em) payload.email = em;
            }
            saveEdit.innerHTML = '...';
            const j = await gja(payload);
            saveEdit.innerHTML = 'Save';
            if (!j || j.error) {
                const err = (j && j.error) || 'error';
                if (err === 'username_taken') editErr.innerHTML = 'Username is taken';
                else if (err === 'invalid_username') editErr.innerHTML = 'Invalid username';
                else if (err === 'invalid_email') editErr.innerHTML = 'Invalid email';
                else if (err === 'unauthorized') editErr.innerHTML = 'Session expired. Log in again.';
                else if (err === 'rate_limited') editErr.innerHTML = 'Too many attempts. Try later.';
                else editErr.innerHTML = String(err);
                editErr.style.display = 'block';
                return;
            }
            if (j.user_name) SN.user.name = j.user_name;
            if (j.first_name != null) SN.user.first_name = j.first_name;
            if (j.last_name != null) SN.user.last_name = j.last_name;
            if (j.email) SN.user.email = j.email;
            if (j.email_status === 'verification_sent') {
                editOk.innerHTML = j.message || 'Check your inbox to confirm this email.';
            } else if (j.email_status === 'claim_sent') {
                editOk.innerHTML = j.message || 'This email is registered. Check the inbox to link accounts.';
            } else if (j.email_status === 'unavailable') {
                editErr.innerHTML = 'This email cannot be used.';
                editErr.style.display = 'block';
                return;
            } else {
                editOk.innerHTML = 'Profile saved';
            }
            editOk.style.display = 'block';
        });
        deleteBtn.addEventListener('click', () => {
            editOk.style.display = 'none';
            editErr.innerHTML = 'Delete is not applied yet.';
            editErr.style.display = 'block';
        });
        formActions.append(cancelEdit, saveEdit, deleteBtn);
        editForm.append(formActions);
        editRoot.append(editForm);
    }


    function wrapPasswordInput(inputEl) {
        const wrap = OA(document.createElement('div'), { className: 'ha-pass-wrap' });
        const btn = OA(document.createElement('button'), {
            className: 'ha-pass-toggle',
            type: 'button',
            title: 'Show password',
            innerHTML: typeof svg_eye !== 'undefined' ? svg_eye : '👁'
        });
        btn.setAttribute('aria-label', 'Show password');
        btn.addEventListener('click', function (ev) {
            ev.preventDefault();
            ev.stopPropagation();
            const show = inputEl.type === 'password';
            inputEl.type = show ? 'text' : 'password';
            btn.innerHTML = show
                ? (typeof svg_eye_off !== 'undefined' ? svg_eye_off : '🙈')
                : (typeof svg_eye !== 'undefined' ? svg_eye : '👁');
            btn.title = show ? 'Hide password' : 'Show password';
            btn.setAttribute('aria-label', btn.title);
        });
        wrap.append(inputEl, btn);
        return wrap;
    }

    function RenderAuthForm(host, opts) {
        opts = opts || {};
        let mode = opts.mode || 'login';
    
        const root = OA(document.createElement('div'), { className: 'auth-form' });
        const errorEl = OA(document.createElement('div'), {
            className: 'login-error',
            style: 'display:none'
        });
        const okEl = OA(document.createElement('div'), {
            className: 'login-ok',
            style: 'display:none;color:#6d6;margin-bottom:8px;font-size:13px'
        });
    
        const userIn = OA(document.createElement('input'), {
            className: 'input focusable',
            type: 'text',
            placeholder: 'Username or Email',
            maxlength: 100
        });
        const emailIn = OA(document.createElement('input'), {
            className: 'input focusable is-hidden',
            type: 'email',
            placeholder: 'Email',
            maxlength: 120
        });
        const nameIn = OA(document.createElement('input'), {
            className: 'input focusable is-hidden',
            type: 'text',
            placeholder: 'Username (optional)',
            maxlength: 40
        });
        const passIn = OA(document.createElement('input'), {
            className: 'input focusable',
            type: 'password',
            placeholder: 'Password',
            maxlength: 100
        });
        const pass2 = OA(document.createElement('input'), {
            className: 'input focusable is-hidden',
            type: 'password',
            placeholder: 'Confirm password',
            maxlength: 100
        });
    
        const submit = OA(document.createElement('div'), {
            className: 'btn btn-model-1',
            innerHTML: 'Log in'
        });
        const switchBtn = OA(document.createElement('div'), {
            className: 'btn btn-model-3',
            innerHTML: 'Create account'
        });
        const resendLink = OA(document.createElement('div'), {
            className: 'auth-link is-hidden',
            innerHTML: 'Resend verification email'
        });
        const forgotLink = OA(document.createElement('div'), {
            className: 'auth-link',
            innerHTML: 'Forgot password?'
        });

        function setHidden(el, hide) {
            if (!el) return;
            if (hide) el.classList.add('is-hidden');
            else el.classList.remove('is-hidden');
        }
    
        function applyMode() {
            errorEl.style.display = 'none';
            okEl.style.display = 'none';
            root.classList.remove('mode-login', 'mode-register', 'mode-forgot');
            if (mode === 'login') {
                setHidden(userIn, false);
                setHidden(emailIn, true);
                setHidden(nameIn, true);
                setHidden(passIn, false);
                setHidden(pass2, true);
                setHidden(resendLink, true);
                setHidden(forgotLink, false);
                setHidden(submit, false);
                setHidden(switchBtn, false);
                submit.innerHTML = 'Log in';
                switchBtn.innerHTML = 'Create account';
                root.classList.add('mode-login');
            } else if (mode === 'register') {
                setHidden(userIn, true);
                setHidden(emailIn, false);
                setHidden(nameIn, false);
                setHidden(passIn, false);
                setHidden(pass2, false);
                setHidden(resendLink, false);
                setHidden(forgotLink, true);
                setHidden(submit, false);
                setHidden(switchBtn, false);
                submit.innerHTML = 'Sign up';
                switchBtn.innerHTML = 'Already have an account?';
                root.classList.add('mode-register');
            } else {
                // forgot: only email
                setHidden(userIn, true);
                setHidden(emailIn, false);
                setHidden(nameIn, true);
                setHidden(passIn, true);
                setHidden(pass2, true);
                setHidden(resendLink, true);
                setHidden(forgotLink, true);
                setHidden(submit, false);
                setHidden(switchBtn, false);
                submit.innerHTML = 'Send reset link';
                switchBtn.innerHTML = 'Back to log in';
                root.classList.add('mode-forgot');
            }
        }
    
        switchBtn.addEventListener('click', () => {
            if (mode === 'forgot') mode = 'login';
            else mode = mode === 'login' ? 'register' : 'login';
            applyMode();
            if (opts.onModeChange) opts.onModeChange(mode);
        });

        forgotLink.addEventListener('click', () => {
            mode = 'forgot';
            applyMode();
            if (opts.onModeChange) opts.onModeChange(mode);
        });

        resendLink.addEventListener('click', async () => {
            errorEl.style.display = 'none';
            okEl.style.display = 'none';
            const email = (mode === 'register' ? emailIn.value : userIn.value).trim().toLowerCase();
            if (!email || email.indexOf('@') < 0) {
                errorEl.innerHTML = 'Enter a valid email first';
                errorEl.style.display = 'block';
                return;
            }
            resendLink.style.opacity = '0.4';
            await AttemptResendVerify(email, errorEl, okEl);
            resendLink.style.opacity = '0.75';
        });
    
        submit.addEventListener('click', async () => {
            errorEl.style.display = 'none';
            okEl.style.display = 'none';
            if (mode === 'login') {
                await AttemptPasswordLogin(
                    userIn.value.trim(),
                    passIn.value,
                    errorEl,
                    null,
                    opts.onSuccess,
                    okEl
                );
            } else if (mode === 'register') {
                await AttemptRegister(
                    emailIn.value.trim(),
                    passIn.value,
                    pass2.value,
                    nameIn.value.trim(),
                    errorEl,
                    okEl
                );
            } else {
                await AttemptRequestPasswordReset(emailIn.value.trim(), errorEl, okEl);
            }
        });
    
        applyMode();
        root.append(errorEl, okEl, userIn, emailIn, nameIn, wrapPasswordInput(passIn), wrapPasswordInput(pass2), submit, switchBtn, forgotLink, resendLink);
        host.append(root);
    }

    async function CRReset(token) {
        clearMainContent();
        const box = OA(document.createElement('div'), {
            className: 'page-header m-top-3',
            style: 'max-width:420px;margin:2rem auto;padding:0 1rem'
        });
        const title = OA(document.createElement('h1'), {
            className: 'title',
            innerHTML: 'Reset password'
        });
        const msg = OA(document.createElement('div'), {
            className: 'text2 m-top-1',
            innerHTML: token ? 'Choose a new password.' : 'Missing reset token.'
        });
        const formHost = OA(document.createElement('div'), { className: 'm-top-2 auth-form' });
        box.append(title, msg, formHost);
        MCNT.appendChild(box);

        if (!token) {
            RenderAuthForm(formHost, { mode: 'forgot' });
            ADE();
            return;
        }

        const errorEl = OA(document.createElement('div'), { className: 'login-error', style: 'display:none' });
        const okEl = OA(document.createElement('div'), { className: 'login-ok', style: 'display:none' });
        const passIn = OA(document.createElement('input'), {
            className: 'input focusable',
            type: 'password',
            placeholder: 'New password',
            maxlength: 100
        });
        const pass2 = OA(document.createElement('input'), {
            className: 'input focusable',
            type: 'password',
            placeholder: 'Confirm new password',
            maxlength: 100
        });
        const submit = OA(document.createElement('div'), {
            className: 'btn btn-model-1',
            innerHTML: 'Update password'
        });
        formHost.append(errorEl, okEl, wrapPasswordInput(passIn), wrapPasswordInput(pass2), submit);

        submit.addEventListener('click', async () => {
            errorEl.style.display = 'none';
            okEl.style.display = 'none';
            const p1 = passIn.value;
            const p2 = pass2.value;
            if (!p1 || p1.length < 6) {
                errorEl.innerHTML = 'Password must be at least 6 characters';
                errorEl.style.display = 'block';
                return;
            }
            if (p1 !== p2) {
                errorEl.innerHTML = 'Passwords do not match';
                errorEl.style.display = 'block';
                return;
            }
            await new Promise(function (resolve) {
                gjl({ a: 'reset_password', token: token, password: p1 }, function (success, j) {
                    if (!success || !j || j.error) {
                        const err = (j && j.error) || 'invalid_token';
                        if (err === 'token_expired') errorEl.innerHTML = 'This link has expired. Request a new reset email.';
                        else if (err === 'rate_limited') errorEl.innerHTML = 'Too many attempts. Try again later.';
                        else if (err === 'password_too_short') errorEl.innerHTML = 'Password must be at least 6 characters';
                        else errorEl.innerHTML = 'Invalid or used reset link.';
                        errorEl.style.display = 'block';
                        resolve(false);
                        return;
                    }
                    msg.innerHTML = 'Password updated. You can log in now.';
                    formHost.innerHTML = '';
                    RenderAuthForm(formHost, { mode: 'login' });
                    if (j.email) {
                        const inp = formHost.querySelector('input[type="text"], input.input');
                        if (inp) inp.value = j.email;
                    }
                    resolve(true);
                });
            });
        });
        ADE();
    }

    function AttemptRequestPasswordReset(email, errorEl, okEl) {
        return new Promise(function (resolve) {
            email = (email || '').trim().toLowerCase();
            if (!email || email.indexOf('@') < 1) {
                errorEl.innerHTML = 'Enter a valid email';
                errorEl.style.display = 'block';
                resolve(false);
                return;
            }
            gjl({ a: 'request_password_reset', email: email }, function (success, j) {
                if (!success || !j) {
                    errorEl.innerHTML = (j && j.error === 'rate_limited')
                        ? 'Too many attempts. Try again later.'
                        : 'Server error';
                    errorEl.style.display = 'block';
                    resolve(false);
                    return;
                }
                if (j.error) {
                    errorEl.innerHTML = j.error === 'rate_limited'
                        ? 'Too many attempts. Try again later.'
                        : (j.error === 'invalid_email' ? 'Invalid email' : String(j.error));
                    errorEl.style.display = 'block';
                    resolve(false);
                    return;
                }
                if (okEl) {
                    okEl.innerHTML = j.mail_sent === false
                        ? 'If this email exists, a reset link will be sent. (Mail could not be sent — check SMTP settings.)'
                        : 'If this email is registered, a reset link has been sent.';
                    okEl.style.display = 'block';
                }
                resolve(true);
            });
        });
    }

    async function CRVerify(token, mode) {
        clearMainContent();
        const box = OA(document.createElement('div'), {
            className: 'page-header m-top-3',
            style: 'max-width:420px;margin:2rem auto;padding:0 1rem'
        });
        const title = OA(document.createElement('h1'), {
            className: 'title',
            innerHTML: mode === 'link' ? 'Link accounts' : 'Email verification'
        });
        const msg = OA(document.createElement('div'), {
            className: 'text2 m-top-1',
            innerHTML: 'Verifying…'
        });
        const formHost = OA(document.createElement('div'), { className: 'm-top-2' });
        box.append(title, msg, formHost);
        MCNT.appendChild(box);

        if (!token) {
            msg.innerHTML = 'Missing verification token.';
            RenderAuthForm(formHost, { mode: 'login' });
            ADE();
            return;
        }

        function finishOk(j) {
            if (j && j.merged) {
                msg.innerHTML = j.message || 'Accounts linked. Please sign in with the email account.';
            } else {
                msg.innerHTML = 'Email verified successfully. You can log in now.';
            }
            RenderAuthForm(formHost, { mode: 'login' });
            if (j && j.email) {
                const inp = formHost.querySelector('input[type="text"], input.input');
                if (inp) inp.value = j.email;
            }
        }

        function finishErr(err) {
            if (err === 'token_expired') {
                msg.innerHTML = 'This link has expired. Request a new email from account settings.';
            } else {
                msg.innerHTML = 'Invalid or already used verification link.';
            }
            RenderAuthForm(formHost, { mode: 'login' });
        }

        await new Promise(function (resolve) {
            // 1) ثبت‌نام قدیمی: verify_email
            gjl({ a: 'verify_email', token: token }, function (success, j) {
                if (success && j && j.ok) {
                    finishOk(j);
                    resolve();
                    return;
                }
                // 2) افزودن/تغییر ایمیل یا لینک مرج
                gjl({ a: 'confirm_email_token', token: token }, function (success2, j2) {
                    if (success2 && j2 && j2.ok) {
                        finishOk(j2);
                    } else {
                        const err = (j2 && j2.error) || (j && j.error) || 'invalid_token';
                        finishErr(err);
                    }
                    resolve();
                });
            });
        });
        ADE();
    }

    function AttemptResendVerify(email, errorEl, okEl) {
        return new Promise(function (resolve) {
            gjl({ a: 'resend_verify_email', email: email }, function (success, j) {
                if (!success || !j) {
                    if (errorEl) {
                        errorEl.innerHTML = 'Server error';
                        errorEl.style.display = 'block';
                    }
                    resolve(false);
                    return;
                }
                if (j.error) {
                    if (errorEl) {
                        errorEl.innerHTML = j.error === 'invalid_email' ? 'Invalid email' : String(j.error);
                        errorEl.style.display = 'block';
                    }
                    resolve(false);
                    return;
                }
                if (okEl) {
                    okEl.innerHTML = j.already_verified
                        ? 'This email is already verified — you can log in.'
                        : 'Verification email sent. Check your inbox.';
                    okEl.style.display = 'block';
                }
                resolve(true);
            });
        });
    }

    function AttemptRegister(email, password, password2, username, errorEl, okEl) {
        return new Promise(function (resolve) {
            email = (email || '').trim().toLowerCase();
            if (!email || email.indexOf('@') < 1) {
                errorEl.innerHTML = 'Enter a valid email';
                errorEl.style.display = 'block';
                resolve(false);
                return;
            }
            if (!password || password.length < 6) {
                errorEl.innerHTML = 'Password must be at least 6 characters';
                errorEl.style.display = 'block';
                resolve(false);
                return;
            }
            if (password !== password2) {
                errorEl.innerHTML = 'Passwords do not match';
                errorEl.style.display = 'block';
                resolve(false);
                return;
            }
            gjl({
                a: 'register_email',
                email: email,
                password: password,
                username: username || ''
            }, function (success, j) {
                if (!success || !j) {
                    errorEl.innerHTML = 'Server error';
                    errorEl.style.display = 'block';
                    resolve(false);
                    return;
                }
                if (j.error) {
                    var msg = j.error;
                    if (j.error === 'email_taken') msg = 'This email is already registered';
                    else if (j.error === 'invalid_email') msg = 'Invalid email';
                    else if (j.error === 'password_too_short') msg = 'Password must be at least 6 characters';
                    else if (j.error === 'invalid_username') msg = 'Invalid username';
                    else if (j.error === 'rate_limited') msg = 'Too many attempts. Try again later.';
                    errorEl.innerHTML = msg;
                    errorEl.style.display = 'block';
                    resolve(false);
                    return;
                }
                if (okEl) {
                    okEl.innerHTML = j.mail_sent === false
                        ? 'Account created, but email could not be sent. Use «Resend verification email».'
                        : 'Account created. Check your email for the verification link.';
                    okEl.style.display = 'block';
                }
                resolve(true);
            });
        });
    }
    
    function buildPairCodeInput(initialCode) {
        const wrap = OA(document.createElement('div'), { className: 'pair-code-wrap' });
        const cells = [];
        let isError = false;
    
        const hidden = OA(document.createElement('input'), {
            type: 'text',
            inputMode: 'numeric',
            autocomplete: 'one-time-code',
            maxlength: 6,
            className: 'pair-code-hidden',
            value: (initialCode || '').replace(/\D/g, '').slice(0, 6)
        });
    
        const row = OA(document.createElement('div'), { className: 'pair-code-cells' });
        for (let i = 0; i < 6; i++) {
            const cell = OA(document.createElement('div'), {
                className: 'pair-code-cell',
                innerHTML: hidden.value[i] || '–'
            });
            cells.push(cell);
            row.append(cell);
        }
    
        function paint() {
            const v = hidden.value.replace(/\D/g, '').slice(0, 6);
            hidden.value = v;
            cells.forEach((c, i) => {
                c.innerHTML = v[i] || '–';
                c.classList.toggle('filled', !!v[i]);
                c.classList.toggle('pair-code-error', isError && !!v[i]);
            });
            wrap.classList.toggle('has-error', isError);
        }
    
        wrap.addEventListener('click', () => hidden.focus());
        hidden.addEventListener('input', () => {
            if (isError) {
                isError = false; // با تایپ جدید، قرمز برداشته شود
            }
            paint();
        });
        paint();
    
        wrap.append(row, hidden);
    
        return {
            wrap,
            getCode: () => hidden.value,
            setCode: (c) => {
                hidden.value = String(c || '').replace(/\D/g, '').slice(0, 6);
                paint();
            },
            setError: (on) => {
                isError = !!on;
                paint();
            }
        };
    }

    async function CRPair(prefillCode) {
        MCNT.innerHTML = '';
    
        const box = OA(document.createElement('div'), { className: 'pair-page' });
        MCNT.append(box);
        ADE();
    
        const initial = String(prefillCode || '').replace(/\D/g, '').slice(0, 6);
    
        // لایهٔ ثابت پیر (کد)
        const pairBlock = OA(document.createElement('div'), { className: 'pair-block' });
        const authHost = OA(document.createElement('div'), { className: 'pair-auth-host' });
    
        pairBlock.append(
            OA(document.createElement('h1'), { innerHTML: 'Pair your hamrahang account' }),
            OA(document.createElement('p'), {
                className: 'pair-hint',
                innerHTML: 'Enter the 6-digit code that is shown on the device'
            })
        );
    
        const codeUi = buildPairCodeInput(initial);
        const err = OA(document.createElement('div'), {
            className: 'pair-error',
            style: 'display:none'
        });
        const nextBtn = OA(document.createElement('div'), {
            className: 'btn btn-model-1',
            innerHTML: 'Next'
        });
    
        pairBlock.append(codeUi.wrap, err, nextBtn);
        box.append(pairBlock, authHost);
    
        function showLoginUnderPair() {
            pairBlock.style.display = '';
            authHost.innerHTML = '';
            RenderAuthForm(authHost, {
                mode: 'login',
                onModeChange: (m) => {
                    if (m === 'register') {
                        // ثبت‌نام زمان‌بر → پیر را مخفی کن
                        pairBlock.style.display = 'none';
                    } else {
                        pairBlock.style.display = '';
                    }
                },
                onSuccess: () => {
                    const c = codeUi.getCode();
                    if (c.length !== 6) {
                        err.innerHTML = 'کد ۶ رقمی را کامل وارد کنید';
                        err.style.display = 'block';
                        return;
                    }
                    authHost.innerHTML = '';
                    finishPair(c, err, nextBtn, codeUi);
                }
            });
        }
    
        nextBtn.addEventListener('click', () => {
            const c = codeUi.getCode();
            if (c.length !== 6) {
                err.innerHTML = 'کد ۶ رقمی را کامل وارد کنید';
                err.style.display = 'block';
                return;
            }
            err.style.display = 'none';
    
            if (!SN.user?.loggedIn || !SN.accessToken) {
                showLoginUnderPair();
                return;
            }
            finishPair(c, err, nextBtn, codeUi);
        });
    
        // کد از URL
        if (initial.length === 6) {
            if (SN.user?.loggedIn && SN.accessToken) {
                nextBtn.innerHTML = '...';
                finishPair(initial, err, nextBtn, codeUi);
            } else {
                showLoginUnderPair();
            }
        }
    }
    
    async function finishPair(code, errEl, nextBtn, codeUi) {
        if (!SN.user?.loggedIn || !SN.accessToken) {
            errEl.innerHTML = 'ابتدا وارد حساب شوید';
            errEl.style.display = 'block';
            if (nextBtn) nextBtn.innerHTML = 'Next';
            return;
        }
    
        if (nextBtn) nextBtn.innerHTML = '...';
    
        gjl({ a: 'confirm_device', code: String(code) }, function (success, j) {
            if (nextBtn) nextBtn.innerHTML = 'Next';
            console.log('confirm_device', success, j);
    
            function markCodeBad() {
                if (codeUi && typeof codeUi.setError === 'function') {
                    codeUi.setError(true);
                    codeUi.setCode(code); // همان کد اشتباه بماند
                }
                const cells = document.querySelectorAll('.pair-code-cell');
                cells.forEach((c) => c.classList.add('pair-code-error'));
            }
    
            function clearCodeBad() {
                if (codeUi && typeof codeUi.setError === 'function') {
                    codeUi.setError(false);
                }
                document.querySelectorAll('.pair-code-cell').forEach((c) => {
                    c.classList.remove('pair-code-error');
                });
            }
    
            if (j && j.error) {
                if (j.error === 'unauthorized') {
                    errEl.innerHTML = 'وارد حساب شوید / نشست منقضی';
                } else if (j.error === 'invalid_or_expired_code') {
                    errEl.innerHTML = 'کد نامعتبر یا منقضی است';
                    markCodeBad();
                    // chp('/pair') نزن
                } else {
                    errEl.innerHTML = String(j.error);
                    markCodeBad();
                }
                errEl.style.display = 'block';
                return;
            }
    
            if (!success || !j) {
                errEl.innerHTML = 'خطا در ارتباط با سرور';
                errEl.style.display = 'block';
                return;
            }
    
            if (j.ok) {
                clearCodeBad();
                if (nextBtn) nextBtn.style.display = 'none';
            
                errEl.style.display = 'block';
                errEl.style.color = 'green';
                errEl.innerHTML = 'دستگاه با موفقیت متصل شد';
            
                // دکمه‌های انتخاب
                let actions = errEl.parentNode && errEl.parentNode.querySelector('.pair-success-actions');
                if (!actions) {
                    actions = OA(document.createElement('div'), { className: 'pair-success-actions' });
                    errEl.insertAdjacentElement('afterend', actions);
                }
                actions.innerHTML = '';
            
                const btnHome = OA(document.createElement('div'), {
                    className: 'btn btn-model-3',
                    innerHTML: 'Home'
                });

                const btnAccount = OA(document.createElement('div'), {
                    className: 'btn btn-model-3',
                    innerHTML: 'Account'
                });
            
                btnHome.addEventListener('click', () => chp('/'));
                btnAccount.addEventListener('click', () => chp('/setting/account'));
            
                actions.append(btnHome, btnAccount);
            }
        });
    }
    
    function countByItemTypes(mapOrLists) {
        // mapOrLists = SN.profile.favorite  → { song: [...], artist: [...] }
        const rows = [];
        for (const t of ITEM_TYPES) {
            const list = mapOrLists?.[t];
            const n = Array.isArray(list) ? list.length : 0;
            if (n > 0) rows.push({ type: t, count: n });
        }
        return rows;
    }

    function renderFavoriteCounts(container) {
        LoadProfile();
        const rows = countByItemTypes(SN.profile.favorite);
        renderTypeCountList(container, rows, 'No favorites yet');
    }
    
    /** از SN.profile.history → [{ type, count }, ...] فقط typeهایی که count > 0 */
    function countHistoryByType() {
        LoadProfile();
        const list = Array.isArray(SN.profile.history) ? SN.profile.history : [];
        const map = {};
    
        for (let i = 0; i < PLAYABLE_TYPES.length; i++) {
            map[PLAYABLE_TYPES[i]] = 0;
        }
    
        for (let i = 0; i < list.length; i++) {
            const row = list[i];
            if (!row || row.type == null) continue;
            const t = String(row.type);
            if (map[t] === undefined) continue;
            map[t]++;
        }
    
        const rows = [];
        for (let i = 0; i < PLAYABLE_TYPES.length; i++) {
            const t = PLAYABLE_TYPES[i];
            if (map[t] > 0) {
                rows.push({ type: t, count: map[t] });
            }
        }
        return rows;
    }

    function renderHistoryCounts(container) {
        if (!container) return;
        const rows = countHistoryByType();
        renderTypeCountList(container, rows, 'No history yet');
    }
    
    /** لیست ساده: type + تعداد (فاوریت / هیستوری / …) */
    function iconForItemType(type) {
        const t = String(type || '').toLowerCase();
        if (t === 'song' || t === 'podcast') return typeof svg_sng !== 'undefined' ? svg_sng : '';
        if (t === 'artist') return typeof svg_usr !== 'undefined' ? svg_usr : '';
        if (t === 'album') return typeof svg_pls !== 'undefined' ? svg_pls : '';
        if (t === 'playlist') return typeof svg_pls !== 'undefined' ? svg_pls : '';
        if (t === 'musicvideo' || t === 'video') return typeof svg_vdo !== 'undefined' ? svg_vdo : '';
        if (t === 'live') return typeof svg_liv !== 'undefined' ? svg_liv : '';
        return typeof svg_sng !== 'undefined' ? svg_sng : '';
    }

    function labelForItemType(type) {
        const map = {
            song: 'Songs',
            podcast: 'Podcasts',
            musicvideo: 'Music Videos',
            video: 'Videos',
            album: 'Albums',
            artist: 'Artists',
            playlist: 'Playlists',
            live: 'Live'
        };
        return map[type] || type;
    }

    function renderTypeCountList(container, rows, emptyText) {
        container.innerHTML = '';
        if (!rows || !rows.length) {
            container.append(
                OA(document.createElement('div'), {
                    className: 'text2',
                    innerHTML: emptyText || 'Nothing here yet'
                })
            );
            return;
        }
        rows.forEach(({ type, count }) => {
            const row = OA(document.createElement('div'), {
                className: 'ha-count-row'
            });
            const ico = OA(document.createElement('div'), {
                className: 'ha-count-icon',
                innerHTML: iconForItemType(type)
            });
            const title = OA(document.createElement('div'), {
                className: 'ha-count-title',
                innerHTML: labelForItemType(type)
            });
            const cnt = OA(document.createElement('div'), {
                className: 'ha-count-num',
                innerHTML: String(count)
            });
            row.append(ico, title, cnt);
            container.append(row);
        });
    }
    
    
    /** merge سرور → لوکال (at بزرگ‌تر می‌ماند؛ سقف per type) */
    function mergeServerHistoryIntoLocal(serverList) {
        LoadProfile();
        if (!Array.isArray(SN.profile.history)) SN.profile.history = [];
        if (!Array.isArray(serverList)) return;
    
        const map = new Map();
        function key(id, type) {
            return String(type) + ':' + String(id);
        }
    
        SN.profile.history.forEach((row) => {
            if (!row || row.id == null) return;
            map.set(key(row.id, row.type || 'song'), {
                id: row.id,
                type: row.type || 'song',
                at: row.at || 0
            });
        });
    
        serverList.forEach((row) => {
            if (!row || row.id == null) return;
            const t = row.type || 'song';
            if (PLAYABLE_TYPES.indexOf(t) === -1) return;
            const k = key(row.id, t);
            const at = row.at || 0;
            const prev = map.get(k);
            if (!prev || at >= (prev.at || 0)) {
                map.set(k, { id: row.id, type: t, at: at });
            }
        });
    
        let merged = Array.from(map.values());
        merged.sort((a, b) => (b.at || 0) - (a.at || 0));
    
        // سقف ۵۰ per type
        const counts = {};
        merged = merged.filter((row) => {
            const t = row.type;
            counts[t] = (counts[t] || 0) + 1;
            return counts[t] <= HISTORY_MAX;
        });
    
        SN.profile.history = merged;
        SaveProfile();
    }
    
    async function fetchServerHistory() {
        if (!SN.user?.loggedIn) return null;
        if (!SN.accessToken && !(await EnsureAccessToken())) return null;
        try {
            const j = await gja({ a: 'get_history' });
            if (!j || j.error || !Array.isArray(j.history)) return null;
            return j.history;
        } catch (err) {
            console.warn('fetchServerHistory failed:', err && err.message);
            return null;
        }
    }
    
    /** دکمه دستی / بخشی از ManualSyncAll */
    async function ManualSyncHistory() {
        if (!SN.user?.loggedIn) return false;
        if (!SN.accessToken && !(await EnsureAccessToken())) return false;

        try {
            const serverList = await fetchServerHistory();
            if (serverList) {
                mergeServerHistoryIntoLocal(serverList);
            }
    
            LoadProfile();
            const items = (SN.profile.history || []).map((row) => ({
                id: row.id,
                type: row.type || 'song',
                at: row.at || Math.floor(Date.now() / 1000)
            }));
    
            if (items.length) {
                const j = await gja({ a: 'sync_history', items: items });
                if (!j || j.error) return false;
                SN._pendingHistory = [];
                SN._lastHistoryFlushAt = Date.now();
            }
    
            return true;
        } catch (err) {
            console.warn('ManualSyncHistory failed:', err && err.message);
            return false;
        }
    }
    
    async function SoftPullHistory() {
        const serverList = await fetchServerHistory();
        if (serverList) mergeServerHistoryIntoLocal(serverList);
    }
    
    function ResetLocalProfile() {
        try {
            localStorage.removeItem(PROFILE_KEY);
        } catch (e) {}
    
        SN.profile = null;
        if (SN.playlist) {
            // فقط لوکال ۱–۹۹ را از SN بردار؛ سروری‌ها با pull دوباره می‌آیند
            Object.keys(SN.playlist).forEach((id) => {
                const n = Number(id);
                if (n >= 1 && n <= LOCAL_PLAYLIST_MAX) delete SN.playlist[id];
            });
        }
        LoadProfile();
        SaveProfile();
    }

    function renderDevicesList(container) {
        container.innerHTML = '';
    
        const devices = (SN.user && SN.user.devices) ? SN.user.devices : [];
        if (!devices.length) {
            container.append(
                OA(document.createElement('div'), {
                    className: 'setting-empty text2',
                    innerHTML: 'No devices found'
                })
            );
            return;
        }
    
        const currentDid = GetOrCreateDeviceId();
    
        devices.forEach(function (dev) {
            const isCurrent = dev.is_current || dev.did === currentDid;
    
            const row = OA(document.createElement('div'), {
                className: 'ha-device-row' + (isCurrent ? ' is-current' : '')
            });

            const ico = OA(document.createElement('div'), {
                className: 'ha-device-icon',
                innerHTML: deviceIconFor(dev)
            });
    
            const info = OA(document.createElement('div'), { className: 'ha-device-info' });
            const title = OA(document.createElement('div'), {
                className: 'ha-device-title',
                innerHTML: (dev.device_label || dev.device_type || 'Device') +
                    (isCurrent ? ' (this device)' : '')
            });
            const meta = OA(document.createElement('div'), {
                className: 'ha-device-meta',
                innerHTML: formatDeviceMeta(dev)
            });
            info.append(title, meta);
            row.append(ico, info);
    
            if (!isCurrent) {
                const removeBtn = OA(document.createElement('div'), {
                    className: 'btn btn-model-3 ha-device-revoke',
                    innerHTML: 'Sign out'
                });
                removeBtn.addEventListener('click', function () {
                    revokeDevice(dev.did, container);
                });
                row.append(removeBtn);
            } else {
                const badge = OA(document.createElement('div'), {
                    className: 'ha-device-badge',
                    innerHTML: 'Current'
                });
                row.append(badge);
            }
    
            container.append(row);
        });
    }
    
    function formatDeviceMeta(dev) {
        const parts = [];
        if (dev.device_type) parts.push(dev.device_type);
        if (dev.ip) parts.push(dev.ip);
        if (dev.last_active) {
            const d = new Date(dev.last_active * 1000);
            parts.push(d.toLocaleDateString('fa-IR') + ' ' + d.toLocaleTimeString('fa-IR', { hour: '2-digit', minute: '2-digit' }));
        }
        return parts.join(' · ');
    }
    
    function refreshDevicesList(container, done) {
        const did = GetOrCreateDeviceId();
    
        gjl({ a: 'list_devices', did: did }, function (success, j) {
            if (success && j && Array.isArray(j.devices) && SN.user) {
                SN.user.devices = j.devices;
                renderDevicesList(container);
            }
            if (done) done(success, j);
        });
    }
    
    function revokeDevice(targetDid, container) {
        gjl({ a: 'revoke_device', did: targetDid }, function (success, j) {
            if (!success || !j || !j.ok) {
                console.warn('revoke failed', j);
                return;
            }
            // از لیست محلی حذف کن
            if (SN.user && Array.isArray(SN.user.devices)) {
                SN.user.devices = SN.user.devices.filter(d => d.did !== targetDid);
            }
            renderDevicesList(container);
        });
    }
    
    async function AttemptPasswordLogin(username, password, errorEl, pane, onSuccess, okEl) {
        errorEl.style.display = 'none';
        if (okEl) okEl.style.display = 'none';
    
        const did = GetOrCreateDeviceId();
    
        gjl(
            { a: 'login_password', username, password, did, device_type: 'webapp' },
            async function (success, j) {
                if (!success || !j) {
                    // ممکن است gjl با error JSON هم success=false بدهد
                    if (j && j.error === 'email_not_verified') {
                        errorEl.innerHTML = 'Email not verified. Check your inbox or resend the link.';
                        errorEl.style.display = 'block';
                        return;
                    }
                    if (j && j.error === 'account_disabled') {
                        errorEl.innerHTML = 'Your account is disabled. Contact support.';
                        errorEl.style.display = 'block';
                        return;
                    }
                    if (j && j.error === 'rate_limited') {
                        errorEl.innerHTML = 'Too many attempts. Try again later.';
                        errorEl.style.display = 'block';
                        return;
                    }
                    errorEl.innerHTML = (j && j.error === 'invalid_credentials')
                        ? 'Wrong username or password'
                        : 'Server connection error';
                    errorEl.style.display = 'block';
                    return;
                }
    
                if (j.error == 'account_disabled') {
                    errorEl.innerHTML = 'Your account is disabled. Contact support.';
                    errorEl.style.display = 'block';
                    return;
                }

                if (j.error == 'email_not_verified') {
                    errorEl.innerHTML = 'Email not verified. Check your inbox or resend the link.';
                    errorEl.style.display = 'block';
                    return;
                }
    
                if (!j.access_token) {
                    errorEl.innerHTML = 'Wrong username or password';
                    errorEl.style.display = 'block';
                    return;
                }
    
                PersistUserSession({
                    id: j.id_user,
                    name: j.user_name || '',
                    first_name: j.first_name || '',
                    last_name: j.last_name || '',
                    email: j.email || '',
                    act: j.act,
                    meta: j.meta || null,
                    photo: j.photo || null,
                    devices: j.devices || []
                }, j.access_token, j.refresh_token);
                
                maybeFlushHistory(true);
                
                if (pane) {
                    RerenderAccountPane(pane);
                }
                if (typeof onSuccess === 'function') {
                    await onSuccess();
                }

                const serverFav = await fetchServerFavorites();
                if (serverFav) mergeServerFavoritesIntoLocal(serverFav);
    
                await SyncPlaylistsAfterLogin(); // فقط get_playlists
    
                if (hasLocalDataToSync()) {
                    showSyncPrompt(async (didSync) => {
                        if (didSync) {
                            await ManualSyncFavorites();
                            await ManualSyncPlaylists();
                        }
                        await HydrateProfileItems();
                        if (pane) {
                            RerenderAccountPane(pane);
                        }
                        
                        if (typeof onSuccess === 'function') {
                            await onSuccess();
                        }

                    });
                } else {
                    await HydrateProfileItems();
                    if (pane) {
                        RerenderAccountPane(pane);
                    }
                    
                    if (typeof onSuccess === 'function') {
                        await onSuccess();
                    }
                }
            }
        );
    }
    
    function RerenderAccountPane(pane) {
        pane.innerHTML = "";
        RenderAccountTab(pane);
        ADE();
    }

    function LogoutUser() {

        var refreshToken = null;
        try {
            refreshToken = localStorage.getItem('ha_rftk');
        } catch (e) {}
    
        if (refreshToken) {
            gjl({ a: 'logout', refresh_token: refreshToken, did: GetOrCreateDeviceId() }, function () {});
        }
    
        SN.user = { loggedIn: false, id: null, name: null, fv: { sng: [], art: [], alb: [] }, playlists: [] };
        SN.accessToken = null;
    
        try {
            localStorage.removeItem('ha_rftk');
            localStorage.removeItem('ha_user');
        } catch (e) {}
        
        stopHistoryFlushTimer();
        SN._pendingHistory = [];
    }
    
    async function RenderFavoriteTab(pane) {
        LoadProfile();
        await HydrateProfileItems();

        const countsBox = OA(document.createElement('div'), { className: 'counts-list' });
        pane.append(countsBox);
        renderFavoriteCounts(countsBox);

        const foot = OA(document.createElement('div'), { className: 'ha-settings-foot' });
        if (SN.user && SN.user.loggedIn) {
            const syncBtn = OA(document.createElement('div'), {
                className: 'btn btn-model-3',
                innerHTML: 'Sync'
            });
            syncBtn.addEventListener('click', async () => {
                syncBtn.innerHTML = '...';
                const ok = await ManualSyncFavorites();
                syncBtn.innerHTML = ok ? 'Synced' : 'Error';
                setTimeout(() => {
                    syncBtn.innerHTML = 'Sync';
                    renderFavoriteCounts(countsBox);
                }, 800);
            });
            foot.append(syncBtn);
        }
        foot.append(
            OA(document.createElement('a'), {
                className: 'btn btn-model-1',
                href: '/library',
                innerHTML: 'See all'
            })
        );
        pane.append(foot);
    }

    async function RenderHistoryTab(pane) {
        LoadProfile();
        const countsBox = OA(document.createElement('div'), { className: 'counts-list' });
        pane.append(countsBox);
        renderHistoryCounts(countsBox);

        const foot = OA(document.createElement('div'), { className: 'ha-settings-foot' });
        if (SN.user && SN.user.loggedIn) {
            const syncBtn = OA(document.createElement('div'), {
                className: 'btn btn-model-3',
                innerHTML: 'Sync'
            });
            syncBtn.addEventListener('click', async () => {
                syncBtn.innerHTML = '...';
                const ok = await ManualSyncHistory();
                syncBtn.innerHTML = ok ? 'Synced' : 'Error';
                setTimeout(() => {
                    syncBtn.innerHTML = 'Sync';
                    renderHistoryCounts(countsBox);
                }, 800);
            });
            foot.append(syncBtn);
        }
        foot.append(
            OA(document.createElement('a'), {
                className: 'btn btn-model-1',
                href: '/library/history',
                innerHTML: 'See all'
            })
        );
        pane.append(foot);
    }
    
    function ShowFavoriteSyncSheet(count, localOnly) {
        // اگر از قبل باز است، دوباره نساز
        if (document.querySelector('.sync-sheet-wrapper')) return;
    
        const dbw = OA(document.createElement('div'), { className: 'bottom-sheet-wrapper sync-sheet-wrapper' });
        const dbc = OA(document.createElement('div'), { className: 'bottom-sheet-container' });
    
        const hed = OA(document.createElement('div'), { className: 'bottom-sheet-header' });
        const title = OA(document.createElement('div'), {
            className: 'texts',
            innerHTML: `<div>همگام‌سازی علاقه‌مندی‌ها</div>
                        <div>${count} مورد فقط روی این دستگاه است</div>`
        });
        hed.append(title);
    
        const cnt = OA(document.createElement('div'), { className: 'bottom-sheet-content' });
        const msg = OA(document.createElement('div'), {
            className: 'bottom-sheet-menu',
            innerHTML: `<div class="item" style="pointer-events:none">
                آیا می‌خواهید این موارد به حساب شما اضافه شوند؟
                <br><small>چیزی حذف نمی‌شود؛ فقط اضافه می‌شود.</small>
            </div>`
        });
        cnt.append(msg);
    
        const syncBtn = OA(document.createElement('div'), {
            className: 'setting-item focusable',
            innerHTML: 'همگام‌سازی با حساب'
        });
    
        const btc = OA(document.createElement('div'), {
            className: 'bottom-sheet-close',
            innerHTML: 'Close'
        });
    
        dbc.append(hed, cnt, syncBtn, btc);
        dbw.append(dbc);
        MCLN.append(dbw);
    
        function closeSheet() {
            dbw.classList.add('translate-to-down');
            setTimeout(() => dbw.remove(), 500);
        }
    
        btc.addEventListener('click', closeSheet);
    
        syncBtn.addEventListener('click', async () => {
            syncBtn.innerHTML = '...';
            const j = await pushLocalFavoritesToServer(localOnly);
            syncBtn.innerHTML = j ? 'انجام شد' : 'خطا — دوباره تلاش کنید';
            if (j) {
                setTimeout(closeSheet, 600);
            } else {
                syncBtn.innerHTML = 'همگام‌سازی با حساب';
            }
        });
    }
    
    async function RenderPlaylistTab(pane) {
        LoadProfile();

        const createBox = OA(document.createElement('div'), {
            className: 'playlist-create auth-form'
        });
        const nameInput = OA(document.createElement('input'), {
            className: 'input focusable',
            type: 'text',
            maxlength: 100,
            placeholder: 'Playlist name'
        });
        const createBtn = OA(document.createElement('div'), {
            className: 'btn btn-model-3',
            innerHTML: 'Create playlist'
        });
        createBtn.addEventListener('click', () => {
            const name = nameInput.value.trim();
            if (!name) return;
            const pl = createPlaylist(name);
            if (!pl) {
                createBtn.innerHTML = 'Limit reached';
                return;
            }
            nameInput.value = '';
            listBox.innerHTML = '';
            renderPlaylistReport(listBox);
            createBtn.innerHTML = 'Created';
            setTimeout(() => { createBtn.innerHTML = 'Create playlist'; }, 800);
        });
        createBox.append(nameInput, createBtn);
        pane.append(createBox);

        await HydrateProfileItems();
        const listBox = OA(document.createElement('div'), { className: 'playlist-tab-list m-top-1' });
        pane.append(listBox);
        renderPlaylistReport(listBox);

        const foot = OA(document.createElement('div'), { className: 'ha-settings-foot' });
        if (SN.user && SN.user.loggedIn) {
            const syncBtn = OA(document.createElement('div'), {
                className: 'btn btn-model-3',
                innerHTML: 'Sync with account'
            });
            syncBtn.addEventListener('click', async () => {
                syncBtn.innerHTML = '...';
                const ok = await ManualSyncPlaylists();
                syncBtn.innerHTML = ok ? 'Synced' : 'Error';
                setTimeout(() => {
                    syncBtn.innerHTML = 'Sync with account';
                    listBox.innerHTML = '';
                    renderPlaylistReport(listBox);
                }, 800);
            });
            foot.append(syncBtn);
        }
        foot.append(
            OA(document.createElement('a'), {
                className: 'btn btn-model-1',
                href: '/library/playlist',
                innerHTML: 'See all'
            })
        );
        pane.append(foot);
    }

    /** گزارش پلی‌لیست‌ها با CRGL (تامب + play + more) */
    function renderPlaylistReport(container) {
        LoadProfile();
        container.innerHTML = '';
        const ids = SN.profile.playlist || [];
        if (!ids.length) {
            container.append(
                OA(document.createElement('div'), {
                    className: 'text2',
                    innerHTML: 'No playlists yet'
                })
            );
            return;
        }
        const oldMCNT = MCNT;
        MCNT = container;
        try {
            CRGL(ids, 'playlist');
        } catch (e) {
            console.error(e);
        }
        MCNT = oldMCNT;
        ADE();
    }
    
    function RenderAudioQualityTab(pane) {
        pane.appendChild(CreateAutoPlayToggle('Audio Auto Play', 'audioAutoPlay'));
        const currentQuality = GetSetting('audioQuality') || 'medium';
        const list = CreateQualityList(currentQuality, (value) => {
            SetSetting('audioQuality', value);
        });
        pane.appendChild(list);
    }
    
    function RenderVideoQualityTab(pane) {
        pane.appendChild(CreateAutoPlayToggle('Video Auto Play', 'videoAutoPlay'));
        const currentQuality = GetSetting('videoQuality') || 'medium';
        const list = CreateQualityList(currentQuality, (value) => {
            SetSetting('videoQuality', value);
        });
        pane.appendChild(list);
    }

    function CreateAutoPlayToggle(label, settingKey) {
        const row = OA(document.createElement('div'), { className: 'ha-autoplay-setting focusable' });
        row.setAttribute('role', 'switch');
        row.setAttribute('tabindex', '0');
        row.setAttribute('aria-label', label);
        const title = OA(document.createElement('span'), { className: 'ha-autoplay-label', innerHTML: label });
        const toggle = OA(document.createElement('span'), { className: 'ha-autoplay-switch' });
        const thumb = OA(document.createElement('span'), { className: 'ha-autoplay-switch-thumb' });
        toggle.appendChild(thumb);
        row.append(title, toggle);

        let enabled = GetSetting(settingKey) === true;
        const sync = () => row.setAttribute('aria-checked', enabled ? 'true' : 'false');
        const change = () => {
            enabled = !enabled;
            SetSetting(settingKey, enabled);
            sync();
        };
        sync();
        row.addEventListener('click', change);
        row.addEventListener('keydown', (ev) => {
            if (ev.key === 'Enter' || ev.key === ' ' || ev.keyCode === 13 || ev.keyCode === 32) {
                ev.preventDefault();
                change();
            }
        });
        return row;
    }
    
    function CreateQualityList(currentValue, onSelect) {
        const options = [
            { value: 'high', label: 'Highest' },
            { value: 'medium', label: 'Medium' },
            { value: 'low', label: 'Lowest' }
        ];
    
        const container = OA(document.createElement('div'), { className: 'quality-list' });
        const items = [];
    
        options.forEach((opt) => {
            const isActive = opt.value === currentValue;
            const item = OA(document.createElement('div'), {
                className: 'quality-item focusable' + (isActive ? ' active' : ''),
                innerHTML: opt.label
            });
            item._value = opt.value;
            items.push(item);
    
            const selectThis = () => {
                items.forEach((el) => el.classList.remove('active'));
                item.classList.add('active');
                if (onSelect) onSelect(opt.value);
            };
    
            item.addEventListener('click', selectThis);
            // focus روی TV ممکن است با اسکرول مدام onSelect بزند؛ اگر وب موبایل است بهتر فقط click
            // item.addEventListener('focus', selectThis);
    
            container.appendChild(item);
        });
    
        return container;
    }

    if (window.addEventListener){
        window.addEventListener("popstate", function(){ chp(); });
    }
    
    function GetSetting(key) {
        return SN.settings ? SN.settings[key] : undefined;
    }
    
    function SetSetting(key, value) {
        if (!SN.settings) SN.settings = {};
        SN.settings[key] = value;
        SaveSettingsToStorage();
    }
    
    function SaveSettingsToStorage() {
        try {
            localStorage.setItem('ha_settings', JSON.stringify(SN.settings));
        } catch (e) {
            console.log('SaveSettingsToStorage failed:', e.message);
        }
    }
    
    function LoadSettingsFromStorage() {
    
        var defaults = {
            audioQuality: 'high',
            videoQuality: 'high',
            audioAutoPlay: false,
            videoAutoPlay: false,
            defaultView: true,
            rotatingHeader: false,
            showImages: false,
            keepControllerVisible: false,
            lyricFontSize: 'md',
            lyricFontSizePx: 16,
            lyricFontFamily: '',
            lyricDisplayMode: 'normal',
            lyricLang: '',
            playerShowLyrics: true,
            sleepTimer: 0,
            repeatMode: 'off',
            shuffleMode: false
        };
    
        try {
            var saved = localStorage.getItem('ha_settings');
            if (saved) {
                var parsed = JSON.parse(saved);
                for (var key in defaults) {
                    if (parsed[key] === undefined) {
                        parsed[key] = defaults[key];
                    }
                }
                SN.settings = parsed;
                return;
            }
        } catch (e) {
            console.log("LoadSettingsFromStorage failed:", e.message);
        }
    
        SN.settings = defaults;
    }
    
    const Arr_sm = [
        ['video', 'top'],
        ['video', 'latest'],
        ['song', 'top'],
        ['song', 'latest'],
        ['artist', 'top'],
        ['playlist', 'top']
    ];

    async function SPA() {

        const search = window.location.search;
        FSRC();
        
        const qParam = getQueryParam(search, 'tgWebAppStartParam');
        let startParam = [];
    
        if (qParam) {
            startParam = qParam.split('==');
        }

        for (const i of Arr_sm) {
            await gjs(i);
        }
        SaveHomeCache();
        LoadProfile();
        LoadSettingsFromStorage();
        ensurePlayer();
        
        CheckLoginStatus(async () => {
            await HydrateProfileItems();
            
            if (startParam[0]) {
                chp(HS + startParam[0]);
            } else {
                chp();
            }
        });

    }

    async function HydrateProfileItems() {
        LoadProfile();
        if (!SN.profile) return;
    
        const fav = SN.profile.favorite || {};
    
        const songIds = [
            ...(fav.song || []),
            ...(fav.podcast || []),
            ...(Array.isArray(SN.profile.history) ? SN.profile.history : [])
        ];
        const uniqueSongs = [...new Set(songIds)];
        if (uniqueSongs.length) {
            await EnsureItems('song', uniqueSongs);
        }
    
        if (fav.album?.length) {
            await EnsureItems('album', fav.album);
        }
        
        if (fav.artist?.length) {
            await EnsureItems('artist', fav.artist);
        }

    }
    
    function getQueryParam(search, name) {
    
        if (!search) {
            return null;
        }
    
        search = search.substring(1);
    
        var params = search.split('&');
    
        for (var i = 0; i < params.length; i++) {
    
            var pair = params[i].split('=');
    
            if (decodeURIComponent(pair[0]) === name) {
    
                return pair.length > 1
                    ? decodeURIComponent(pair.slice(1).join('='))
                    : '';
            }
        }
    
        return null;
    }
    
    try { CRNB(); } catch (e) {}
    try { CRFT(); } catch (e) {}
    SPA();
    
    function CRNF(message) {
        const dtx = OA(document.createElement('div'), { className: 'error-message-container' });
        const tx1 = OA(document.createElement('div'), {
            className: 'text1 m-top-1-5',
            innerHTML: 'Page not found!'
        });
        const tx2 = OA(document.createElement('div'), {
            className: 'text2',
            innerHTML: message || 'The requested page was not found'
        });
        const btn = OA(document.createElement('button'), {
            className: 'btn btn-sm btn-model-4 m-top-1-5',
            type: 'button',
            innerHTML: 'Back to home'
        });
        dtx.append(tx1, tx2, btn);
        MCNT.append(dtx);
        btn.addEventListener('click', function () { chp(HP); });
        try {
            document.title = 'Page not found | Hamrahang';
        } catch (e) {}
        try { ADE(); } catch (e) {}
    }
    
    function liveMediaType(item) {
        return String(item && item.media_type || '').toLowerCase() === 'video' ? 'video' : 'audio';
    }

    function liveRoute(item) {
        if (!item || item.id == null) return HLV;
        const slug = item.url || item.slug || String(item.id);
        return HLV + encodeURIComponent(item.id) + '/' + encodeURIComponent(slug);
    }

    function splitLiveMediaIds(ids) {
        const split = { video: [], audio: [] };
        for (const value of (Array.isArray(ids) ? ids : [])) {
            const id = value && typeof value === 'object' ? value.id : value;
            const item = SN.live && SN.live[id] ? SN.live[id] : null;
            if (!item) continue;
            split[liveMediaType(item)].push(item.id);
        }
        return split;
    }

    function appendLiveTypeHeader(title) {
        const head = OA(document.createElement('div'), { className: 'section-header live-owner-header m-top-2' });
        const icon = OA(document.createElement('span'), { className: 'live-type-icon', innerHTML: typeof svg_liv !== 'undefined' ? svg_liv : '' });
        const label = OA(document.createElement('h2'), { className: 'title', innerHTML: title });
        icon.style.display = 'inline-flex';
        icon.style.width = '38px';
        icon.style.height = '38px';
        icon.style.marginRight = '12px';
        icon.style.alignItems = 'center';
        icon.style.justifyContent = 'center';
        icon.style.flex = '0 0 38px';
        head.style.justifyContent = 'flex-start';
        head.append(icon, label);
        MCNT.append(head);
    }

    function appendLiveOwnerHeader(owner) {
        const head = OA(document.createElement('div'), { className: 'section-header live-owner-header m-top-2' });
        const avatar = OA(document.createElement('div'), { className: 'live-owner-image' });
        const title = OA(document.createElement('h2'), { className: 'title', innerHTML: owner && owner.name ? owner.name : 'Hamrahang' });
        const thumb = owner && owner.meta ? owner.meta.tmb : null;

        avatar.style.width = '42px';
        avatar.style.height = '42px';
        avatar.style.marginRight = '12px';
        avatar.style.borderRadius = '50%';
        avatar.style.overflow = 'hidden';
        avatar.style.background = '#333';
        avatar.style.display = 'inline-flex';
        avatar.style.alignItems = 'center';
        avatar.style.justifyContent = 'center';
        avatar.style.flex = '0 0 42px';

        if (thumb) {
            const img = OA(document.createElement('img'), { src: UT + thumb + '.jpg', alt: owner.name || 'Owner' });
            img.style.width = '100%';
            img.style.height = '100%';
            img.style.objectFit = 'cover';
            avatar.append(img);
        } else {
            avatar.textContent = (owner && owner.name ? owner.name : 'H').charAt(0);
        }

        head.style.justifyContent = 'flex-start';
        head.append(avatar, title);
        MCNT.append(head);
    }

    async function openLiveDetail(id, callback) {
        LoadLiveCache();
        let loadFailed = false;

        try {
            let item = SN.live && SN.live[id] ? SN.live[id] : null;
            if (!item || !item.full) {
                await EnsureItems('live', [id]);
            }

            item = SN.live && SN.live[id] ? SN.live[id] : null;
            if (item && liveMediaType(item) === 'audio') {
                await CREP(id, 'live', callback);
                return;
            }
            if (item && liveMediaType(item) === 'video') {
                await CRVP(id, 'live');
                if (callback) callback();
                return;
            }
        } catch (err) {
            loadFailed = true;
            console.warn('Live detail dispatch failed:', err && err.message ? err.message : err);
        }

        CRNF(loadFailed ? 'Unable to load Live channel' : 'Live channel not found');
        if (callback) callback();
    }

    function CRLV(P, QS, callback) {
        const routeMap = {
            latest: {
                path: 'latest',
                rootAlias: true,
                fetch: ['live', 'latest'],
                getIds: () => Array.isArray(SN.latest_live) ? SN.latest_live : []
            }
        };

        const routeKey = P || 'latest';
        if (/^\d+$/.test(routeKey)) {
            openLiveDetail(routeKey, callback);
            return;
        }

        const route = routeMap[routeKey];
        if (!route) {
            CRNF('Unknown Live route: ' + routeKey);
            if (callback) callback();
            return;
        }

        LoadLiveCache();
        const cachedIds = route.getIds().slice();
        const basePath = HLV.replace(/\/+$/, '');
        const routePath = (HLV + (route.path || routeKey)).replace(/\/+$/, '');
        const isLiveRoute = () => {
            const path = (window.location.pathname || '').replace(/\/+$/, '');
            return path === routePath || (route.rootAlias && path === basePath);
        };

        function draw(ids) {
            if (!isLiveRoute()) return;
            const valid = [];
            const groups = new Map();

            for (const value of (Array.isArray(ids) ? ids : [])) {
                const id = value && typeof value === 'object' ? value.id : value;
                const item = SN.live && SN.live[id] ? SN.live[id] : null;
                if (!item) continue;
                valid.push(item.id);

                const owner = item.owner || null;
                const ownerId = owner && owner.id != null ? String(owner.id) : '0';
                if (!groups.has(ownerId)) groups.set(ownerId, { owner, ids: [] });
                groups.get(ownerId).ids.push(item.id);
            }

            MCNT.innerHTML = '';
            if (!valid.length) {
                MCNT.append(OA(document.createElement('div'), { className: 'error-message-container', innerHTML: '<div class="text1 m-top-1-5">No Live channels found.</div>' }));
                if (callback) callback();
                return;
            }

            // Ownerless/system channels are always first: Video, then Audio.
            const system = groups.get('0');
            if (system) {
                const split = splitLiveMediaIds(system.ids);
                if (split.video.length) {
                    appendLiveTypeHeader('پخش زنده تصویری');
                    CRSC(split.video, 'live', null, { aspectRatio: '16:9' });
                }
                if (split.audio.length) {
                    appendLiveTypeHeader('پخش زنده صوتی');
                    CRSC(split.audio, 'live');
                }
            }

            for (const [ownerId, group] of groups.entries()) {
                if (ownerId === '0') continue;
                appendLiveOwnerHeader(group.owner || { name: 'Hamrahang' });
                const split = splitLiveMediaIds(group.ids);
                if (split.video.length) CRSC(split.video, 'live', null, { aspectRatio: '16:9' });
                if (split.audio.length) CRSC(split.audio, 'live');
            }

            try { ADE(); } catch (e) {}
            if (callback) callback();
        }

        if (cachedIds.length) {
            draw(cachedIds);
            // Background refresh updates the local database, then redraws the cards.
            gjs(route.fetch).then(function (result) {
                if (result && result.error) throw new Error(result.error);
                if (isLiveRoute()) draw(route.getIds());
            }).catch(function (err) {
                console.warn('Live background refresh failed:', err && err.message ? err.message : err);
            });
            return;
        }

        MCNT.append(OA(document.createElement('div'), { className: 'page-loading-container', innerHTML: '<div class="spinner-large"></div>' }));
        gjs(route.fetch).then(function (result) {
            if (result && result.error) throw new Error(result.error);
            if (isLiveRoute()) draw(route.getIds());
        }).catch(function (err) {
            if (!isLiveRoute()) return;
            MCNT.innerHTML = '';
            MCNT.append(OA(document.createElement('div'), { className: 'error-message-container', innerHTML: '<div class="text1 m-top-1-5">Unable to load Live channels.</div>' }));
            console.warn('Live initial load failed:', err && err.message ? err.message : err);
            if (callback) callback();
        });
    }


    // Home lists are cached together as references only. Full card records stay in their
    // normal SN tables; promoted keeps its original mixed order through { id, type } refs.
    const HOME_CACHE_KEY = 'ha_home';
    const HOME_LIST_KEYS = [
        'promoted',
        'top_video',
        'top_song',
        'latest_song',
        'latest_video',
        'top_artist',
        'top_playlist'
    ];
    const HOME_PROMOTED_TYPES = ['song', 'podcast', 'video', 'musicvideo', 'album'];

    function SaveHomeCache() {
        const cache = { savedAt: Date.now() };
        HOME_LIST_KEYS.forEach((key) => {
            const value = key === 'promoted' ? SN.promoted : SN[key];
            if (Array.isArray(value)) {
                cache[key] = key === 'promoted'
                    ? value.map(item => ({ id: item.id, type: item.type }))
                    : value.slice();
            } else {
                cache[key] = [];
            }
        });

        try {
            localStorage.setItem(HOME_CACHE_KEY, JSON.stringify(cache));
        } catch (e) {
            console.warn('Home cache save failed:', e && e.message ? e.message : e);
        }
    }

    function PromotedItemExists(item) {
        return !!(item && item.id != null && item.type &&
            SN[item.type] && SN[item.type][item.id]);
    }

    function StorePromotedMiniCards(items) {
        const groups = { song: [], video: [], album: [] };
        items.forEach((item) => {
            if (item.type === 'song' || item.type === 'podcast') groups.song.push(item);
            else if (item.type === 'video' || item.type === 'musicvideo') groups.video.push(item);
            else if (item.type === 'album') groups.album.push(item);
        });

        if (groups.song.length) mergeResolvedItems('song', groups.song);
        if (groups.video.length) mergeResolvedItems('video', groups.video);
        if (groups.album.length) mergeResolvedItems('album', groups.album);

        const missing = items.filter(item => !PromotedItemExists(item));
        if (missing.length) {
            throw new Error('Promoted Mini Cards could not be stored: ' + missing.length);
        }
    }

    async function LoadPromotedHomeFeed() {
        try {
            const response = await gjs(['media', 'promoted']);
            if (!response || response.error ||
                !Array.isArray(response.song) ||
                !Array.isArray(response.video) ||
                !Array.isArray(response.album)) {
                throw new Error(response && response.error ? response.error : 'Invalid promoted feed');
            }

            // The API groups cards by canonical table. Restore the mixed feed
            // using the globally unique position; subtype comes from meta.type.
            const freshItems = [];
            ['song', 'video', 'album'].forEach(group => {
                response[group].forEach(item => {
                    const type = group === 'album'
                        ? 'album'
                        : String(item && item.meta && item.meta.type || '');
                    freshItems.push({
                        ...item,
                        type: type,
                        id: String(item && item.id != null ? item.id : ''),
                        position: Number(item && item.position)
                    });
                });
            });

            if (freshItems.some(item =>
                !item.id || HOME_PROMOTED_TYPES.indexOf(item.type) === -1 ||
                !Number.isInteger(item.position) || item.position <= 0 ||
                !item.name || (item.type !== 'album' && !item.meta)
            )) throw new Error('Promoted feed contains incomplete Mini Cards');

            if (new Set(freshItems.map(item => item.position)).size !== freshItems.length) {
                throw new Error('Promoted feed contains duplicate positions');
            }

            freshItems.sort((a, b) => a.position - b.position);

            StorePromotedMiniCards(freshItems.map(item => ({
                ...item,
                artists: Array.isArray(item.artists)
                    ? item.artists.map(artist =>
                        artist && typeof artist === 'object' ? { ...artist } : artist
                    )
                    : item.artists
            })));

            // SN.promoted remains references only; card data stays in its current SN tables.
            SN.promoted = freshItems.map(item => ({ id: item.id, type: item.type }));
            SaveHomeCache();
        } catch (e) {
            console.warn('Promoted feed refresh failed:', e && e.message ? e.message : e);
            if (!Array.isArray(SN.promoted)) SN.promoted = [];
        }

        return SN.promoted.filter(PromotedItemExists);
    }

    async function CRHP(P, QS) {
    
        const tabsConfig = [
            { key: 'top',      label: 'Featured', qs: 'top' },
            { key: 'latest',   label: 'Latest',   qs: 'latest' },
            { key: 'trending', label: 'Trending', qs: 'trending' },
            { key: 'popular',  label: 'Popular',  qs: 'popular' }
        ];
    
        const routeMap = {
            // ---- داده‌های عمومی ----
            'promoted':       { key: 'promoted',       label: 'Promoted',           type: 'mixed' },
            'video_top':      { key: 'top_video',      label: null,                href: '/video/top',      fetch: ['video', 'top'],      type: 'musicvideo' },
            'song_top':       { key: 'top_song',       label: 'Top Songs',         href: '/song/top',       fetch: ['song', 'top'],       type: 'song' },
            'song_latest':    { key: 'latest_song',    label: 'New Tracks',        href: '/song/latest',    fetch: ['song', 'latest'],    type: 'song' },
            'video_latest':   { key: 'latest_video',   label: 'New Music Videos',  href: '/video/latest',   fetch: ['video', 'latest'],   type: 'musicvideo' },
            'artist_top':     { key: 'top_artist',     label: 'Top Artist',        href: '/artist/top',     fetch: ['artist', 'top'],     type: 'artist' },
            'playlist_top':   { key: 'top_playlist',   label: 'Top Playlist',      href: '/playlist/top',   fetch: ['playlist', 'top'],   type: 'playlist' },
    
            // ---- بخش‌های کاربر ----
            'user_history_song': {    key: 'history', label: 'Recently Played', href: '/library/history/song',    type: 'user', source: 'history', itemType: 'song', listMode: 'carousel'},
            'user_history_podcast': {    key: 'history', label: 'Recently Played Podcasts', href: '/library/history/podcast',    type: 'user', source: 'history', itemType: 'podcast', listMode: 'carousel'},
            'user_history_musicvideo': {    key: 'history', label: 'Recently Played Music Videos', href: '/library/history/musicvideo',    type: 'user', source: 'history', itemType: 'musicvideo', listMode: 'carousel'},
            'user_history_video': {    key: 'history', label: 'Recently Played Videos', href: '/library/history/video',    type: 'user', source: 'history', itemType: 'video', listMode: 'carousel'},
            'user_fav_song':        { key: 'favorite.song',  label: 'Your Favorite',     href: null,   type: 'user', source: 'favorite.song', itemType: 'song' },
            'user_fav_artist':      { key: 'favorite.artist',label: 'Your Followed',     href: null,   type: 'user', source: 'favorite.artist', itemType: 'artist' },
            'user_fav_album':       { key: 'favorite.album', label: 'Your Bookmark',     href: null,   type: 'user', source: 'favorite.album', itemType: 'album' },
            'user_fav_musicvideo':  { key: 'favorite.musicvideo', label: 'Your Favorite',     href: null,   type: 'user', source: 'favorite.musicvideo', itemType: 'musicvideo' }
        };

        // ترتیب کامل صفحه هوم (همه‌چیز از اینجا مدیریت می‌شود)
        const homeOrder = [
            'promoted',
            'video_top',
            'song_top',
            'song_latest',
            'video_latest',
            'user_history_song',
            'user_history_podcast',
            'user_history_musicvideo',
            'user_history_video',
            'playlist_top',
            'artist_top',
            
        ];

        // ---- صفحه اصلی ----
        if (!P) {
            await renderHome();
            return;
        }
    
        // ---- مسیرهای جزئیات ----
        if (P === 'video' && !routeMap[`video_${QS}`]) {
            await CRVP(QS);
            return;
        }
        if (P === 'song' && !routeMap[`song_${QS}`]) {
            await CREP(QS,'song');
            return;
        }
        if (P === 'album') {
            await CREP(QS,'album');
            return;
        }
        if (P === 'playlist') {
            await CRPP(QS,'playlist');
            return;
        }
        if (P === 'artist' && !routeMap[`artist_${QS}`]) {
            await CRAP(QS);
            return;
        }
    
        // ---- مسیرهای لیست ----
        const routeKey = `${P}_${QS}`;
        const route = routeMap[routeKey];
    
        if (!route) {
            console.log('CRHP: Unknown route:', P, QS);
            CRNF();
            return;
        }
    
        if (SN[route.key]?.length) {
            renderList(route);
            return;
        }
    
        await gjs(route.fetch);
        renderList(route);
    
    
        // ========================================
        function renderList(route) {
            const ar = SN[route.key];
            if (!ar || !ar.length) return;
    
            // تب‌ها
            const tabContainer = OA(document.createElement('div'), { className: 'main-tabs m-top-1' });
            const currentType = route.type === 'musicvideo' ? 'video' : route.type;
    
            tabsConfig.forEach(tab => {
                const href = `/${currentType}/${tab.qs}`;
                const isActive = (QS === tab.qs);
    
                const el = OA(document.createElement('a'), {
                    className: 'item' + (isActive ? ' active' : ''),
                    href: href,
                    innerHTML: tab.label
                });
                tabContainer.append(el);
            });
    
            MCNT.append(tabContainer);
    
            // محتوا
            if (route.type === 'video' || route.type === 'musicvideo') {
                const grid = CRGC(ar, route.type);
                if (grid) MCNT.appendChild(grid);
            }
            if (route.type === 'song' || route.type === 'podcast' || route.type === 'album' || route.type === 'playlist') {
                CRGL(ar, route.type);
            }
            if (route.type === 'artist') {
                const grid = CRGC(ar, route.type);
                if (grid) MCNT.appendChild(grid);
            }

            ADE();
        }
    
    
        // ========================================
        async function renderHome() {
            LoadProfile();
        
            for (const key of homeOrder) {
                const route = routeMap[key];
                if (!route) continue;
        
                // ---- Combined promoted feed ----
                if (route.type === 'mixed') {
                    const promotedItems = await LoadPromotedHomeFeed();
                    if (!promotedItems.length) continue;

                    if (route.label) {
                        const hed = OA(document.createElement('div'), { className: 'section-header m-top-3' });
                        hed.append(OA(document.createElement('h2'), {
                            className: 'title',
                            innerHTML: route.label
                        }));
                        MCNT.append(hed);
                    }

                    CRSC(promotedItems, 'mixed', null, { aspectRatio: '16:9' });
                    continue;
                }

                // ---- بخش‌های کاربر ----
                if (route.type === 'user') {
                    const data = getUserData(route.source, route.itemType);
                    if (!data || !data.length) continue;
                
                    let readyIds = data;
                    if (route.itemType && ITEM_TYPES.indexOf(route.itemType) !== -1) {
                        readyIds = await EnsureItems(route.itemType, data);
                    }
                    if (!readyIds.length) continue;
                
                    if (route.label) {
                        const hed = OA(document.createElement('div'), { className: 'section-header m-top-3' });
                        const ht = OA(document.createElement('h2'), {
                            className: 'title',
                            innerHTML: route.label
                        });
                        if (route.href) {
                            const ha = OA(document.createElement('a'), {
                                className: 'see-all',
                                innerHTML: 'See All',
                                href: route.href
                            });
                            hed.append(ht, ha);
                        } else {
                            hed.append(ht);
                        }
                        MCNT.append(hed);
                    }
                
                    if (route.itemType === 'musicvideo' || route.itemType === 'video') {
                        CRSC(readyIds, route.itemType);
                    } else {
                        CRSC(readyIds, route.itemType);
                    }
                    continue;
                }
        
                // ---- بخش‌های عادی ----
                const ar = SN[route.key];
                if (!ar || !ar.length) continue;
        
                if (route.label) {
                    const hed = OA(document.createElement('div'), { className: 'section-header m-top-3' });
                    const ht  = OA(document.createElement('h2'), { className: 'title', innerHTML: route.label });
        
                    if (route.href) {
                        const ha = OA(document.createElement('a'), {
                            className: 'see-all',
                            innerHTML: 'See All',
                            href: route.href
                        });
                        hed.append(ht, ha);
                    } else {
                        hed.append(ht);
                    }
                    MCNT.append(hed);
                }
        
                if (route.type === 'musicvideo') CRSC(ar, 'musicvideo');
                if (route.type === 'song' || route.type === 'podcast' || route.type === 'album' || route.type === 'playlist') {
                    CRSC(ar, route.type);
                }
                if (route.type === 'artist') CRSC(ar, 'artist');
            }
        console.log(SN);
            ADE();
        }
    
    
        // تابع کمکی برای خواندن داده کاربر از روی مسیر نقطه‌ای
        function getUserData(path, itemType) {
            if (!SN.profile) return null;
        
            if (path === 'history') {
                const list = SN.profile.history || [];
                if (!itemType) return list;
                return list
                    .filter((row) => row && row.type === itemType)
                    .map((row) => row.id);
            }
            if (path === 'favorite.song') return SN.profile.favorite?.song;
            if (path === 'favorite.artist') return SN.profile.favorite?.artist;
            if (path === 'favorite.album') return SN.profile.favorite?.album;
            if (path === 'favorite.musicvideo') return SN.profile.favorite?.musicvideo;
            return null;
        }
    }
    
    async function CRLP(P, QS) {

        const routeMap = {
            history_song: {
                label: 'Recently Played',
                source: 'history',
                itemType: 'song',
                listMode: 'line',
                href: '/library/history/song'
            },
            history_podcast: {
                label: 'Recently Played Podcasts',
                source: 'history',
                itemType: 'podcast',
                listMode: 'line',
                href: '/library/history/podcast'
            },
            history_musicvideo: {
                label: 'Recently Played Music Videos',
                source: 'history',
                itemType: 'musicvideo',
                listMode: 'grid',
                href: '/library/history/musicvideo'
            },
            history_video: {
                label: 'Recently Played Videos',
                source: 'history',
                itemType: 'video',
                listMode: 'grid',
                href: '/library/history/video'
            },
    
            playlist: {
                label: 'Your Playlists',
                source: 'playlist',
                itemType: 'playlist',
                listMode: 'line',
                href: '/library/playlist'
            },
            favorite_song: {
                label: 'Your Favorite Songs',
                source: 'favorite.song',
                itemType: 'song',
                listMode: 'line',
                href: '/library/favorite/song'
            },
            favorite_artist: {
                label: 'Your Followed',
                source: 'favorite.artist',
                itemType: 'artist',
                listMode: 'carousel',
                href: '/library/favorite/artist'
            },
            favorite_album: {
                label: 'Your Bookmark Albums',
                source: 'favorite.album',
                itemType: 'album',
                listMode: 'line',
                href: '/library/favorite/album'
            },
            favorite_video: {
                label: 'Your Bookmark Videos',
                source: 'favorite.video',
                itemType: 'video',
                listMode: 'grid',
                href: '/library/favorite/video'
            },
            favorite_playlist: {
                label: 'Your Bookmark Playlists',
                source: 'favorite.playlist',
                itemType: 'playlist',
                listMode: 'carousel',
                href: '/library/favorite/playlist'
            },
            favorite_podcast: {
                label: 'Your Bookmark Podcasts',
                source: 'favorite.podcast',
                itemType: 'podcast',
                listMode: 'line',
                href: '/library/favorite/podcast'
            },
            favorite_musicvideo: {
                label: 'Your Favorite Music Videos',
                source: 'favorite.musicvideo',
                itemType: 'musicvideo',
                listMode: 'grid',
                href: '/library/favorite/musicvideo'
            },
            favorite_live: {
                label: 'Your Bookmark TV Live',
                source: 'favorite.live',
                itemType: 'live',
                listMode: 'live',
                href: '/library/favorite/live'
            }
        };
    
        // خلاصه library: اول بقیه، آخر چهار تاریخچه (مثل هوم)
        const libraryOrder = [
            'playlist',
            'favorite_song',
            'favorite_musicvideo',
            'favorite_artist',
            'favorite_album',
            'favorite_playlist',
            'favorite_live',
            'history_song',
            'history_podcast',
            'history_musicvideo',
            'history_video'
        ];
    
        // /library
        if (!P) {
            await renderLibrary();
            return;
        }
    
        // /library/history/song → P=history, QS=song
        // /library/favorite/song → P=favorite, QS=song
        // /library/playlist → P=playlist
        let routeKey = P;
        if (P === 'history' && QS) {
            routeKey = 'history_' + QS;
        } else if (P === 'favorite' && QS) {
            routeKey = 'favorite_' + QS;
        }
    
        const route = routeMap[routeKey];
        if (!route) {
            console.log('CRLP: Unknown route:', P, QS);
            await renderLibrary();
            return;
        }
    
        await renderLibrarySection(route);
        ADE();
    
        async function renderLibrarySection(route) {
            LoadProfile();
    
            const data = getUserData(route.source, route.itemType);
            if (!data || !data.length) {
                MCNT.append(
                    OA(document.createElement('div'), {
                        className: 'text2 m-top-1',
                        innerHTML: 'موردی نیست'
                    })
                );
                return;
            }
    
            let readyIds = data;
            if (ITEM_TYPES.indexOf(route.itemType) !== -1) {
                readyIds = await EnsureItems(route.itemType, data);
            }
            if (!readyIds.length) return;

            if (route.listMode === 'live') {
                renderLiveFavoriteRows(readyIds, false);
                return;
            } else {
                const hed = OA(document.createElement('div'), { className: 'section-header m-top-1' });
                hed.append(
                    OA(document.createElement('h1'), {
                        className: 'title',
                        innerHTML: route.label
                    })
                );
                MCNT.append(hed);
            }
    
            if (route.listMode === 'line') {
                CRGL(readyIds, route.itemType);
            } else if (route.listMode === 'grid') {
                const grid = CRGC(readyIds, route.itemType);
                if (grid) MCNT.appendChild(grid);
            } else {
                CRSC(readyIds, route.itemType);
            }
        }
    
        async function renderLibrary() {
            LoadProfile();
    
            for (const key of libraryOrder) {
                const route = routeMap[key];
                if (!route) continue;
    
                const data = getUserData(route.source, route.itemType);
                if (!data || !data.length) continue;
    
                let readyIds = data;
                if (ITEM_TYPES.indexOf(route.itemType) !== -1) {
                    readyIds = await EnsureItems(route.itemType, data);
                }
                if (!readyIds.length) continue;
    
                if (route.listMode === 'live') {
                    renderLiveFavoriteRows(readyIds, true);
                    continue;
                }

                const hed = OA(document.createElement('div'), { className: 'section-header m-top-3' });
                const ht = OA(document.createElement('h2'), {
                    className: 'title',
                    innerHTML: route.label
                });
                const ha = OA(document.createElement('a'), {
                    className: 'see-all',
                    innerHTML: 'See All',
                    href: route.href
                });
                hed.append(ht, ha);
                MCNT.append(hed);
    
                CRSC(readyIds, route.itemType);
            }
    
            ADE();
        }
        
        // Live favorites are stored under one type but displayed as TV and Radio rows.
        function renderLiveFavoriteRows(ids, withSeeAll) {
            const groups = splitLiveMediaIds(ids);
            const rows = [
                { ids: groups.video, label: 'Your Bookmark TV Live', mediaType: 'video' },
                { ids: groups.audio, label: 'Your Bookmark Radio Live', mediaType: 'audio' }
            ];

            rows.forEach((row) => {
                if (!row.ids || !row.ids.length) return;

                const hed = OA(document.createElement('div'), {
                    className: 'section-header ' + (withSeeAll ? 'm-top-3' : 'm-top-1')
                });
                hed.append(OA(document.createElement(withSeeAll ? 'h2' : 'h1'), {
                    className: 'title',
                    innerHTML: row.label
                }));

                if (withSeeAll) {
                    hed.append(OA(document.createElement('a'), {
                        className: 'see-all',
                        innerHTML: 'See All',
                        href: '/library/favorite/live'
                    }));
                }

                MCNT.append(hed);
                CRSC(row.ids, 'live', null, { aspectRatio: row.mediaType === 'video' ? '16:9' : '1:1' });
            });
        }

        function getUserData(path, itemType) {
            if (!SN.profile) return null;
        
            if (path === 'history') {
                const list = Array.isArray(SN.profile.history) ? SN.profile.history : [];
                return list
                    .filter((row) => {
                        if (!row || row.id == null) return false;
                        if (!itemType) return true;
                        return String(row.type) === String(itemType);
                    })
                    .map((row) => row.id);
            }
            if (path === 'playlist') {
                return SN.profile.playlist || [];
            }
            if (path.indexOf('favorite.') === 0) {
                const t = path.slice(9);
                return (SN.profile.favorite && SN.profile.favorite[t]) || [];
            }
            return null;
        }
    }

    async function CRAP(q) {
        
        const e = await UART(['artist', q]);
        if (!e) {
            CRNF('Artist not found');
            return;
        }

        var au = e.url;


        var dhc = OA(document.createElement("div"), {className: "page-detail-header-container"});
        var dtn = OA(document.createElement("div"), {className: "thumbail rounded-circle"});
        var spn = OA(document.createElement("span"), {
            className: "placeholder rounded-circle",
            innerHTML: svg_sng
        });

        dtn.append(spn);

        const thumb = e.meta && e.meta?.tmb || null;
        if (thumb) dtn.append(OA(document.createElement('img'), {className: "rounded-circle", src: UT+thumb+".jpg" }));

        var dct = OA(document.createElement("div"), {className: "content"});
        var tlt = OA(document.createElement("div"), {className: "title"});
        var th1 = OA(document.createElement("h1"), {
            title: e.name_fa,
            innerHTML: e.name
        });

        tlt.append(th1);


        const dtl = OA(document.createElement("div"), {className: "detailes"});
        let dtlv = '';
        if (e.meta.flw) {
            dtlv += e.meta.flw + ' Followers'
            
        }
        dtl.innerHTML = dtlv;

        dct.append(tlt, dtl);
        dhc.append(dtn, dct);
        MCNT.append(dhc);
        applyPageBackdrop(e, dhc);


        const dac = OA(document.createElement("div"), {
            className: "page-detail-actions"
        });

        const dpl = OA(document.createElement("div"), {
            className: "play",
            innerHTML: svg_rdo
        });

        dpl.addEventListener('click', () => {
            if (!e.songs || !e.songs.length) return;
            setPlayQueue(e.songs, e.songs[0], 'song');
        });

        const isFav = IsFavorite('artist', e.id);
        const bfl = OA(document.createElement('div'), {
            className: 'btn btn-sm ' + (isFav ? 'btn-model-4' : 'btn-model-3'),
            innerHTML: isFav ? 'Following' : 'Follow'
        });
        
        bfl.addEventListener('click', () => {
            const nowFavorite = ToggleFavorite('artist', e.id);
        
            // متن
            bfl.innerHTML = nowFavorite ? 'Following' : 'Follow';
        
            // کلاس‌ها
            bfl.classList.remove('btn-model-3', 'btn-model-4');
            bfl.classList.add(nowFavorite ? 'btn-model-4' : 'btn-model-3');
        });
            
        var dbs = OA(document.createElement("div"), {
            className: "btn btn-model-1",
            innerHTML: svg_sha
        });
        
        dbs.addEventListener('click', () => {
            copyText(
                window.location.href,
                isLive ? 'Live link copied to clipboard' : 'Artist link copied to clipboard'
            );
        });
        
        const mor = OA(document.createElement('div'), { className: 'btn btn-model-1', innerHTML: svg_dot });
        mor._item = e;
        mor.addEventListener("click", ()=>{
                 CRBW(e.id,'artist');
            },false);

        dac.append(dpl, bfl, dbs, mor);
        MCNT.append(dac);


        // آرایهٔ خالی در JS truthy است — فقط وقتی آیتم دارد سکشن بساز
        if (Array.isArray(e.songs) && e.songs.length) {
            var shd = OA(document.createElement("div"), {
                className: "section-header m-top-3",
                innerHTML: '<h2 class="title">Latest Songs</h2>'
            });
            MCNT.append(shd);
            CRSC(e.songs, 'song');
        }

        if (Array.isArray(e.musicvideos) && e.musicvideos.length) {
            var shdMv = OA(document.createElement("div"), {
                className: "section-header m-top-3",
                innerHTML: '<h2 class="title">Latest Music videos</h2>'
            });
            MCNT.append(shdMv);
            CRSC(e.musicvideos, 'musicvideo');
        }

        if (Array.isArray(e.songs) && e.songs.length) {
            var shd2 = OA(document.createElement("div"), {
                className: "section-header m-top-3",
                innerHTML: '<h2 class="title">Songs</h2>'
            });
            MCNT.append(shd2);
            CRGL(e.songs, 'song');
        }

        if (Array.isArray(e.albums) && e.albums.length) {
            var shd3 = OA(document.createElement("div"), {
                className: "section-header m-top-3",
                innerHTML: '<h2 class="title">Albums</h2>'
            });
            MCNT.append(shd3);
            CRSC(e.albums, 'album');
        }

        if (e.meta) {
            const abt = CRAB(e.meta);
            // فقط اگر CRAB واقعاً محتوا ساخت (نه هدر خالی About)
            if (abt && abt.childNodes && abt.childNodes.length) {
                const sabt = OA(document.createElement("div"), {
                    className: "section-header m-top-3",
                    innerHTML: '<h2 class="title">About Artist</h2>'
                });
                MCNT.appendChild(sabt);
                MCNT.appendChild(abt);
            }
        }
        
        ADE();
    
    }
    
    async function CREP(q,T,callback) {
        const isLive = T === 'live';
        let e = null;
        let url = HS;

        if (T == 'song') {e = await USNG(['song', q]); url = HS; }
        if (T == 'album') {e = await ULBM(['album', q]); url = HL; }
        if (T == 'artist') {e = await UART(['artist', q]); url = HA; }
        if (T == 'podcast') {e = await USNG(['podcast', q]); url = HS; }
        if (isLive) {
            LoadLiveCache();
            e = SN.live && SN.live[q] ? SN.live[q] : null;
            if (!e || !e.full) {
                await EnsureItems('live', [q]);
                e = SN.live && SN.live[q] ? SN.live[q] : null;
            }
            url = HLV;
        }

        if (!e) {
            CRNF(isLive ? 'Live channel not found' : (T === 'album' ? 'Album not found' : 'Track not found'));
            if (callback) callback();
            return;
        }

        if (isLive) {
            document.title = (e.name || 'Live') + ' | Hamrahang';
        }
    
        //AudLst[0] = e;
    
        // ---- هدر ----
        const dhc = OA(document.createElement('div'), { className: 'page-detail-header-container' });
        const dtn = OA(document.createElement('div'), { className: 'thumbail' });
        const spn = OA(document.createElement('span'), { className: 'placeholder', innerHTML: isLive ? (typeof svg_liv !== 'undefined' ? svg_liv : svg_sng) : svg_sng });
        dtn.append(spn);
    
        const thumb = e.meta?.tmb || null;
        if (thumb) dtn.append(OA(document.createElement('img'), { src: `${UT}${thumb}.jpg` }));
    
        const dct = OA(document.createElement('div'), { className: 'content' });
        const tlt = OA(document.createElement('div'), { className: 'title' });
        const th1 = OA(document.createElement('h1'), {
            title: e.name_fa || '',
            innerHTML: e.name || ''
        });
        tlt.append(th1);
        
        // هنرمند
        const art = OA(document.createElement('div'), { className: 'artists', innerHTML: isLive ? '' : 'By ' });
        if (isLive) {
            const owner = e.owner && typeof e.owner === 'object' ? e.owner : null;
            art.textContent = owner && owner.name ? 'Live by ' + owner.name : 'Live stream';
        } else if (e.artists && e.artists.length > 0) {
            const firstArtistId = typeof e.artists[0] === 'object' ? e.artists[0].id : e.artists[0];
            const artist = SN.artist?.[firstArtistId];
            if (artist) {
                const ali = OA(document.createElement('a'), {
                    href: `${HA}${artist.id}/${artist.url || ''}`,
                    innerHTML: artist.name || ''
                });
                art.append(ali);
            }
        }
    
        const dtl = OA(document.createElement('div'), { className: 'detailes' });
        const dtc = OA(document.createElement('div'), { className: 'detaile' });
        if (e.meta) {
            const parts = [];
        
            if (e.meta.ncp != null && e.meta.ncp !== '') {
                parts.push(svg_playc + ' ' + e.meta.ncp);
            }
        
            if (e.meta.rls) {
                const releaseDate = new Date(e.meta.rls);
                if (!isNaN(releaseDate.getTime())) {
                    parts.push(
                        svg_cal + ' ' + releaseDate.toLocaleDateString('en-US', {
                            day: '2-digit',
                            month: 'short',
                            year: 'numeric'
                        })
                    );
                }
            }
        
            if (e.meta.dur != null && e.meta.dur !== '') {
                parts.push(svg_dur + ' ' + formatQueueDuration(e.meta) || '');
            }
            dtc.innerHTML = parts.join(' &nbsp;&nbsp; ');
        }

        if (!isLive) {
            const artl = CRAL(e.artists);
            dtl.append(dtc, artl);
        } else {
            dtl.append(dtc);
        }
        
        dct.append(tlt, art, dtl);
        
        let dlc = null;
        if (!isLive) {
            dlc = OA(document.createElement('div'), { className: 'lyric' });
            dlc.setAttribute('data-ha-lrc', '1');
            dlc.style.setProperty('--ha-lyric-box-size', '20px');
            dlc.classList.add('ha-lyric-skin');
        }

        dhc.append(dtn, dct);
        if (dlc) dhc.append(dlc);
        applyPageBackdrop(e, dhc);
        MCNT.append(dhc);
        // Lyrics belong to catalog audio items, not Live channels.
        try {
            if (!isLive && LyricsEngine.hasLyrics(e)) {
                LyricsEngine.mount(dlc, null, 'normal', e);
            }
        } catch (err) {}

        // ---- دکمه‌های اکشن ----
        const dac = OA(document.createElement('div'), { className: 'page-detail-actions' });
        const dbp = OA(document.createElement('div'));
        
        if (T === 'album') {
            dbp.className = 'play';
            dbp.innerHTML = svg_rdo;
            dbp.addEventListener('click', (ev) => {
                ev.preventDefault();
                ev.stopPropagation();
                const ids = Array.isArray(e.songs) ? e.songs : [];
                if (!ids.length) return;
                setPlayQueue(ids, ids[0], 'song');
            });
        } else {
            dbp.className = 'play-pause';
            dbp.setAttribute('data-item-id', String(e.id));
            dbp.innerHTML = svg_plys;
            dbp.addEventListener('click', (ev) => {
                ev.preventDefault();
                ev.stopPropagation();
        
                const type = isLive
                    ? 'live'
                    : (T === 'podcast' || (e.meta && e.meta.type === 'podcast') ? 'podcast' : 'song');

                const P = ensurePlayer();
                const np = P.nowPlaying;
                const same =
                    np &&
                    Number(np.id) === Number(e.id) &&
                    np.type === type &&
                    np.player === 'audio';
        
                if (same) {
                    TogglePlayPause();
                    return;
                }
        
                setPlayQueue([{ id: e.id, type }], e.id, type);
            });
        }
    
        const isFav = IsFavorite(T, e.id);
        const dbf = OA(document.createElement('div'), {
            className: 'btn btn-model-1 focusable',
            innerHTML: isFav ? svg_fav2 : svg_fav
        });
    
        dbf.addEventListener('click', () => {
            const nowFavorite = ToggleFavorite(T, e.id);
            dbf.innerHTML = nowFavorite ? svg_fav2 : svg_fav;
        });
    
        
        const dbd = OA(document.createElement('div'), { className: 'btn btn-model-1', innerHTML: svg_dons });
        dbd.addEventListener('click', () => {
            CRBW(e.id, T, 'don', { fresh: true });
        });

        var dbs = OA(document.createElement("div"), {
            className: "btn btn-model-1",
            innerHTML: svg_sha
        });
        
        dbs.addEventListener('click', () => {
            copyText(
                window.location.href,
                isLive ? 'Live link copied to clipboard' : 'Artist link copied to clipboard'
            );
        });
        
        const mor = OA(document.createElement('div'), { className: 'btn btn-model-1', innerHTML: svg_dot });
        mor._item = e;
        mor.addEventListener("click", ()=>{
                 CRBW(e.id,T);
            },false);
    
        // دانلود برای song / podcast
        const showDon = (T === 'song' || T === 'podcast');
        dac.append(dbp, dbf, showDon ? dbd : '', dbs, mor);
        MCNT.append(dac);
        
        if (!isLive && e.lyrics){
            const dpl = OA(document.createElement('div'), { className: 'page-lyric-box' });
            const shl2 = OA(document.createElement("div"), {
                className: "section-header m-top-3",
                innerHTML: '<h2 class="title">Lyric</h2>'
            });
            
            const dlr = OA(document.createElement('div'), { className: 'lyric m-top-2' });
            dlr.setAttribute('data-ha-lrc', '1');
            dlr.style.setProperty('--ha-lyric-box-size', '20px');
            dlr.classList.add('ha-lyric-skin');
            
            try {
                if (LyricsEngine.hasLyrics(e)) {
                    LyricsEngine.mount(dlr, null, 'normal', e);
                }
            } catch (err) {}
            dpl.append(shl2,dlr);
            MCNT.appendChild(dpl);
        }
        
        if (!isLive && e.songs) {

            const shd2 = OA(document.createElement("div"), {
                className: "section-header m-top-3",
                innerHTML: '<h2 class="title">Songs</h2>'
            });

            MCNT.append(shd2);

            CRGL(e.songs, 'song');
        }

        // song2video → ویدیو / موزیک‌ویدیو مرتبط (کروسل افقی)
        const relMv = Array.isArray(e.musicvideos) ? e.musicvideos : [];
        const relV = Array.isArray(e.videos) ? e.videos : [];
        if (!isLive && (relMv.length || relV.length)) {
            const shdV = OA(document.createElement('div'), {
                className: 'section-header m-top-3',
                innerHTML: '<h2 class="title">Videos</h2>'
            });
            MCNT.append(shdV);
            if (relMv.length) CRSC(relMv, 'musicvideo');
            if (relV.length) CRSC(relV, 'video');
        }
        
        if (!isLive && Array.isArray(e.artists) && e.artists.length) {
            const grid = CRGC(e.artists, 'artist');
            if (grid) {
                const dal = OA(document.createElement('div'), { className: 'page-artists-list' });
                const shd2 = OA(document.createElement("div"), {
                    className: "section-header m-top-3",
                    innerHTML: '<h2 class="title">Artists</h2>'
                });
                dal.append(shd2, grid);
                MCNT.appendChild(dal);
            }
        }

        if (e.meta && (e.meta.des || e.meta.rls || e.meta.ncp != null || e.meta.dur != null)) {
            const sabt = OA(document.createElement("div"), {
                className: "section-header m-top-3",
                innerHTML: '<h2 class="title">About ' + (isLive ? 'Live' : T) + '</h2>'
            });
            const abt = CRAB(e.meta);
            MCNT.appendChild(sabt);
            MCNT.appendChild(abt);
        }

        ADE();
        if (callback) callback();
    }
    
    function CRAB(m) {

        const abt = OA(document.createElement("div"), {className: "about-container"});
    
        if (m.rls) {
            var sfn = OA(document.createElement("span"), {
                className: "text1 m-top-1",
                textContent: "Release date"
            });

            var sp1 = OA(document.createElement("span"), {
                className: "text2",
                textContent: new Date(m.rls).toLocaleString("en-us", {
                day: "2-digit",
                month: "short",
                year: "numeric"
            })});
            abt.append(sfn, sp1);
        }
        
        if (m.bd) {
            var sfn = OA(document.createElement("span"), {
                className: "text1 m-top-1",
                textContent: "Born"
            });

            var sp1 = OA(document.createElement("span"), {
                className: "text2",
                textContent: new Date(m.bd).toLocaleString("en-us", {
                day: "2-digit",
                month: "short",
                year: "numeric"
            })});

            abt.append(sfn, sp1);
        }

        if (m.ins) {

            var sfn = OA(document.createElement("span"), {
                className: "text1 m-top-1",
                innerHTML: "Instagram"
            });

            var sp1 = OA(document.createElement("span"), {
                className: "text2",
                innerHTML: "@" + m.ins
            });

            abt.append(sfn, sp1);
        }
    
    
        if (m.tlg) {

            var sfn = OA(document.createElement("span"), {
                className: "text1 m-top-1",
                innerHTML: "Telegram"
            });

            var sp1 = OA(document.createElement("span"), {
                className: "text2",
                innerHTML: "@" + m.tlg
            });

            abt.append(sfn, sp1);
        }
    
        if (m.ncp != null) {
            var sfn = OA(document.createElement("span"), {
                className: "text1 m-top-1",
                textContent: "Play count"
            });

            var sp1 = OA(document.createElement("span"), {
                className: "text2",
                textContent: m.ncp
            });
            abt.append(sfn, sp1);
        }
    
        if (m.dur != null) {
            var dur = parseInt(m.dur, 10);
            var dmin = Math.floor(dur / 60);
            var dsec = dur % 60;
    
            var sfn = OA(document.createElement("span"), {
                className: "text1 m-top-1",
                textContent: "Duration"
            });

            var sp1 = OA(document.createElement("span"), {
                className: "text2",
                textContent: dmin + ":" + (dsec < 10 ? "0" : "") + dsec
            });
            abt.append(sfn, sp1);
        }
    
        if (m.des) {
            var sfn = OA(document.createElement("span"), {
                className: "text1 m-top-1",
                textContent: "Description"
            });

            var sp1 = OA(document.createElement("div"), {
                className: "text2",
                textContent: m.des
            });
    
            sp1.style.whiteSpace = "pre-wrap";
            abt.append(sfn, sp1);
        }
        
        return abt;
    }
    
    async function resolveVideoItem(q) {
        // فقط فول‌کارت کافی است — مینی‌کارت از song2video فاقد songs است
        if (SN.musicvideo && SN.musicvideo[q] && SN.musicvideo[q].full) {
            return SN.musicvideo[q];
        }
        if (SN.video && SN.video[q] && SN.video[q].full) {
            return SN.video[q];
        }
    
        try {
            await gjs(['video', q]);
        } catch (err) {
            console.warn('resolveVideoItem failed', q, err);
            return null;
        }
    
        if (SN.musicvideo && SN.musicvideo[q]) return SN.musicvideo[q];
        if (SN.video && SN.video[q]) return SN.video[q];
        return null;
    }
    
    function enterInlineVideoStage(stage, thumbWrap, videoSlot, inlineBar) {
        if (!Video || !videoSlot) return;
    
        const P = ensurePlayer();
        const previousInline = P.inlineVideo;
        
        const lyricsVisible = (
            previousInline &&
            previousInline.stage === stage
        )
            ? previousInline.lyricsVisible !== false
            : true;
        
        P.inlineVideo = {
            stage: stage,
            thumbWrap: thumbWrap,
            videoSlot: videoSlot,
            inlineBar: inlineBar,
            itemId: P.nowPlaying ? P.nowPlaying.id : null,
            lyricsVisible: lyricsVisible
        };
    
        stage.classList.add('is-playing');
        if (thumbWrap) thumbWrap.classList.add('vis-none');
    
        videoSlot.appendChild(Video);
        Video.classList.remove('vis-none');
        Video.controls = false;
    
        if (inlineBar) inlineBar.classList.remove('vis-none');
        syncInlineVideoLyrics(P.nowPlaying && P.nowPlaying.item);
    }
    
    function rehomeVideoToPlayer() {
        if (!Video || !Player) return;
        if (Video.parentNode !== Player) {
            Player.insertBefore(Video, Player.firstChild);
        }
    }
    
    function remountInlineVideoIfPossible() {
        const P = ensurePlayer();
        const iv = P.inlineVideo;
        if (!iv || !iv.videoSlot) {
            rehomeVideoToPlayer();
            return;
        }
        // stage هنوز در DOM است؟
        if (!document.body.contains(iv.videoSlot)) {
            P.inlineVideo = null;
            rehomeVideoToPlayer();
            return;
        }
        // همان ویدیوی در حال پخش
        if (P.nowPlaying && P.nowPlaying.player === 'video') {
            enterInlineVideoStage(iv.stage, iv.thumbWrap, iv.videoSlot, iv.inlineBar);
            return;
        }
        rehomeVideoToPlayer();
    }
    
    async function CRVP(q, T) {
        const isLive = T === 'live';
        let e = null;
        if (isLive) {
            LoadLiveCache();
            e = SN.live && SN.live[q] ? SN.live[q] : null;
            if (!e || !e.full) {
                await EnsureItems('live', [q]);
                e = SN.live && SN.live[q] ? SN.live[q] : null;
            }
        } else {
            e = await resolveVideoItem(q);
        }
        if (!e) {
            CRNF(isLive ? 'Live channel not found' : 'Video not found');
            return;
        }
    
        const actualType = isLive ? 'live' : ((e.meta && e.meta.type === 'video') ? 'video' : 'musicvideo');
        if (isLive) document.title = (e.name || 'Live') + ' | Hamrahang';
        const dhc = OA(document.createElement('div'), {className: 'page-detail-header-container video-page-header'});
        const stage = OA(document.createElement('div'), {className: 'video-stage ratio ratio-16x9'});
        const thumbWrap = OA(document.createElement('div'), {className: 'video-stage-thumb'});
        // ویدیو: tmv اولویت دارد، بعد tmb
        const thumb = (e.meta && (e.meta.tmv || e.meta.tmb)) ? (e.meta.tmv || e.meta.tmb) : null;
        if (thumb) {
            thumbWrap.append(OA(document.createElement('img'), { className: 'video-poster', src: UT + thumb + '.jpg' }));
        }

        const videoSlot = OA(document.createElement('div'), {className: 'video-stage-slot'});
        const inlineBar = OA(document.createElement('div'), {className: 'video-inline-controls vis-none'});
        const seek = OA(document.createElement('input'), {
            type: 'range',
            className: 'video-inline-seek',
            min: 0,
            max: 100,
            step: 0.1,
            value: 0
        });
        
        const row = OA(document.createElement('div'), { className: 'video-inline-row' });
        const times = OA(document.createElement('div'), { className: 'video-inline-times' });
        const tCur = OA(document.createElement('span'), { className: 't-cur', innerHTML: '0:00' });
        const tSep = OA(document.createElement('span'), { innerHTML: ' / ' });
        const tDur = OA(document.createElement('span'), { className: 't-dur', innerHTML: '0:00' });
        times.append(tCur, tSep, tDur);
        
        const actions = OA(document.createElement('div'), { className: 'video-inline-actions' });
        const subBtn = OA(document.createElement('div'), {
            className: 'video-inline-st',
            title: 'Subtitles',
            innerHTML: svg_sub
        });
        
        subBtn.addEventListener('click', () => {
            const P = ensurePlayer();
            const iv = P.inlineVideo;
        
            if (!iv) return;
        
            iv.lyricsVisible = iv.lyricsVisible === false;
        
            syncInlineVideoLyrics(
                P.nowPlaying && P.nowPlaying.item
            );
        });
        
        const fsBtn = OA(document.createElement('div'), {
            className: 'video-inline-fs',
            title: 'Fullscreen',
            innerHTML: svg_fsc
        });
        fsBtn.addEventListener('click', openPlayerShell);
        
        actions.append(subBtn, fsBtn);
        row.append(times, actions);
        inlineBar.append(seek, row);

        stage.append(thumbWrap, videoSlot, inlineBar);
        // تا قبل از play: inlineBar.classList.add('vis-none');

        dhc.append(stage);
    
        const dct = OA(document.createElement('div'), { className: 'content' });
        const tlt = OA(document.createElement('div'), { className: 'title' });
        tlt.append(
            OA(document.createElement('h1'), {
                title: e.name_fa || '',
                innerHTML: e.name || ''
            })
        );

        const art = OA(document.createElement('div'), { className: 'artists', innerHTML: isLive ? '' : 'By ' });
        if (isLive) {
            const owner = e.owner && typeof e.owner === 'object' ? e.owner : null;
            art.textContent = owner && owner.name ? 'Live by ' + owner.name : 'Live stream';
        } else if (e.artists && e.artists.length > 0) {
            const firstArtistId = typeof e.artists[0] === 'object' ? e.artists[0].id : e.artists[0];
            const artist = SN.artist?.[firstArtistId];
            if (artist) {
                const ali = OA(document.createElement('a'), {
                    href: `${HA}${artist.id}/${artist.url || ''}`,
                    innerHTML: artist.name || ''
                });
                art.append(ali);
            }
        }
    
        const dtl = OA(document.createElement('div'), { className: 'detailes' });
        if (!isLive) {
            const artl = CRAL(e.artists);
            dtl.appendChild(artl);
        }
        
        dct.append(tlt, art, dtl);

        dhc.append(dct);
        applyPageBackdrop(e, dhc);
        MCNT.append(dhc);
    
        const dac = OA(document.createElement('div'), {
            className: 'page-detail-actions'
        });
        
        const dbp = OA(document.createElement('div'), {
            className: 'play-pause',
            innerHTML: svg_plys
        });
        dbp.setAttribute('data-item-id', String(e.id));
        
        dbp.addEventListener('click', (ev) => {
            ev.preventDefault();
            ev.stopPropagation();
            if (isNowPlayingId(e.id, 'video')) {
                TogglePlayPause();
                enterInlineVideoStage(stage, thumbWrap, videoSlot, inlineBar);
                return;
            }
            startThisVideo();
        });
    
        const isFav = IsFavorite(actualType, e.id);
        const dbf = OA(document.createElement('div'), {
            className: 'btn btn-model-1',
            innerHTML: isFav ? svg_fav2 : svg_fav
        });
        dbf.addEventListener('click', () => {
            const now = ToggleFavorite(actualType, e.id);
            dbf.innerHTML = now ? svg_fav2 : svg_fav;
        });
    
        let dbd = null;
        if (!isLive) {
            dbd = OA(document.createElement('div'), {
                className: 'btn btn-model-1',
                innerHTML: svg_dons
            });
            dbd.addEventListener('click', () => {
                CRBW(e.id, actualType, 'don', { fresh: true });
            });
        }

        const dbs = OA(document.createElement('div'), {
            className: 'btn btn-model-1',
            innerHTML: svg_sha
        });
        dbs.addEventListener('click', () => {
            copyText(window.location.href, 'Link copied');
        });
    
        const mor = OA(document.createElement('div'), {
            className: 'btn btn-model-1',
            innerHTML: svg_dot
        });
        mor.addEventListener('click', () => {
            CRBW(e.id, actualType);
        });
    
        if (dbd) dac.append(dbp, dbf, dbd, dbs, mor);
        else dac.append(dbp, dbf, dbs, mor);
        MCNT.append(dac);

        // song2video → آهنگ‌های مرتبط
        const relSongs = !isLive && Array.isArray(e.songs) ? e.songs : [];
        if (relSongs.length) {
            const shdS = OA(document.createElement('div'), {
                className: 'section-header m-top-3',
                innerHTML: '<h2 class="title">Songs</h2>'
            });
            MCNT.append(shdS);
            CRGL(relSongs, 'song');
        }

        if (!isLive && Array.isArray(e.artists) && e.artists.length) {
            const grid = CRGC(e.artists, 'artist');
            if (grid) {
                const dal = OA(document.createElement('div'), { className: 'page-artists-list' });
                const shd2 = OA(document.createElement("div"), {
                    className: "section-header m-top-3",
                    innerHTML: '<h2 class="title">Artists</h2>'
                });
                dal.append(shd2, grid);
                MCNT.appendChild(dal);
            }
        }
    
        function startThisVideo() {
            const P = ensurePlayer();
            const same =
                P.nowPlaying &&
                P.nowPlaying.player === 'video' &&
                Number(P.nowPlaying.id) === Number(e.id);
        
            if (same) {
                // از قبل همین ویدیو است → فقط pause/play
                TogglePlayPause();
                enterInlineVideoStage(stage, thumbWrap, videoSlot, inlineBar);
                return;
            }
        
            setPlayQueue([{ id: e.id, type: actualType }], e.id, actualType);
            enterInlineVideoStage(stage, thumbWrap, videoSlot, inlineBar);
        }
        
        const P = ensurePlayer();
        const sameVideo =
            P.nowPlaying &&
            P.nowPlaying.player === 'video' &&
            Number(P.nowPlaying.id) === Number(e.id);
        
        if (sameVideo) {
            enterInlineVideoStage(stage, thumbWrap, videoSlot, inlineBar);
        }
    
        ADE();
    }
    

    var _pageBackdropToken = 0;

    function ensureBackdropShell() {
        if (!MCNT) return null;
        var box = null;
        for (var i = 0; i < MCNT.children.length; i++) {
            if (MCNT.children[i].classList && MCNT.children[i].classList.contains('gradient-color-container')) {
                box = MCNT.children[i];
                break;
            }
        }
        if (!box) {
            box = document.createElement('div');
            box.className = 'gradient-color-container vis-none';
            var layer = document.createElement('div');
            layer.className = 'page-gradient-layer';
            box.appendChild(layer);
            if (MCNT.firstChild) MCNT.insertBefore(box, MCNT.firstChild);
            else MCNT.appendChild(box);
        } else {
            // مهاجرت از کلاس قدیمی ratio-21x9
            var oldL = box.querySelector('.page-backdrop-layer, .ratio.ratio-21x9');
            if (oldL && !oldL.classList.contains('page-gradient-layer')) {
                oldL.className = 'page-gradient-layer';
            }
            if (!box.querySelector('.page-gradient-layer')) {
                var layer2 = document.createElement('div');
                layer2.className = 'page-gradient-layer';
                box.appendChild(layer2);
            }
        }
        return box;
    }

    function clearHeaderArt() {
        var arts = document.querySelectorAll('.page-header-art');
        for (var i = 0; i < arts.length; i++) arts[i].remove();
        var headers = document.querySelectorAll('.page-detail-header-container.has-header-art');
        for (var j = 0; j < headers.length; j++) headers[j].classList.remove('has-header-art');
    }

    function clearPageBackdrop() {
        _pageBackdropToken++;
        clearHeaderArt();
        if (!MCNT) return;
        var box = null;
        for (var i = 0; i < MCNT.children.length; i++) {
            if (MCNT.children[i].classList && MCNT.children[i].classList.contains('gradient-color-container')) {
                box = MCNT.children[i];
                break;
            }
        }
        if (!box) return;
        box.classList.add('vis-none');
        box.classList.remove('is-art', 'is-color');
        var layer = box.querySelector('.page-gradient-layer');
        if (layer) {
            layer.style.backgroundImage = '';
            layer.style.backgroundColor = '';
        }
    }

    /** پاک کردن محتوای صفحه بدون نابود کردن شل گرادیان */
    function clearMainContent() {
        if (!MCNT) return;
        clearPageBackdrop();
        var kids = Array.prototype.slice.call(MCNT.children);
        for (var i = 0; i < kids.length; i++) {
            if (kids[i].classList && kids[i].classList.contains('gradient-color-container')) continue;
            kids[i].remove();
        }
        ensureBackdropShell();
    }

    function extractDominantColor(url, cb) {
        if (!url) { cb(null); return; }
        var img = new Image();
        img.crossOrigin = 'anonymous';
        img.onload = function () {
            try {
                var c = document.createElement('canvas');
                var w = 32, h = 32;
                c.width = w;
                c.height = h;
                var ctx = c.getContext('2d', { willReadFrequently: true });
                ctx.drawImage(img, 0, 0, w, h);
                var data = ctx.getImageData(0, 0, w, h).data;
                var r = 0, g = 0, b = 0, n = 0;
                for (var i = 0; i < data.length; i += 16) {
                    var a = data[i + 3];
                    if (a < 32) continue;
                    r += data[i];
                    g += data[i + 1];
                    b += data[i + 2];
                    n++;
                }
                if (!n) { cb(null); return; }
                r = Math.round(r / n);
                g = Math.round(g / n);
                b = Math.round(b / n);
                r = Math.round(r * 0.72);
                g = Math.round(g * 0.72);
                b = Math.round(b * 0.72);
                cb({ r: r, g: g, b: b });
            } catch (err) {
                cb(null);
            }
        };
        img.onerror = function () { cb(null); };
        img.src = url;
    }

    /** art فقط داخل هدر — ارتفاع = مادر؛ گرید را به هم نمی‌زند */
    function applyHeaderArt(headerEl, artUrl) {
        if (!headerEl || !artUrl) return;
        headerEl.classList.add('has-header-art');
        var layer = headerEl.querySelector(':scope > .page-header-art');
        if (!layer) {
            layer = document.createElement('div');
            layer.className = 'page-header-art';
            headerEl.insertBefore(layer, headerEl.firstChild);
        }
        layer.style.backgroundImage =
            'linear-gradient(to bottom,' +
            ' rgba(18,18,18,0.1) 0%,' +
            ' rgba(18,18,18,0.35) 45%,' +
            ' rgba(18,18,18,0.85) 78%,' +
            ' rgba(18,18,18,0.98) 100%),' +
            ' url("' + artUrl + '")';
        layer.style.backgroundSize = 'cover, cover';
        layer.style.backgroundPosition = 'center top, center top';
    }

    /**
     * گرادیان رنگ → فقط .gradient-color-container در main-content
     * تصویر art → فقط داخل headerEl (.page-detail-header-container)
     */
    function applyPageBackdrop(item, headerEl) {
        var token = ++_pageBackdropToken;
        clearHeaderArt();
        if (!item || !item.meta) {
            clearPageBackdrop();
            return;
        }

        var artKey = item.meta.art || null;
        var colorKey = item.meta.tmb || item.meta.tmv || null;

        // 1) art روی هدر
        if (artKey && headerEl) {
            applyHeaderArt(headerEl, UT + artKey + '.jpg');
        }

        // 2) گرادیان رنگ در main-content (از تامب — نه خود تصویر تامب)
        var box = ensureBackdropShell();
        if (!box) return;
        var layer = box.querySelector('.page-gradient-layer');
        if (!layer) return;

        if (!colorKey) {
            // بدون تامب: اگر art داریم گرادیان را خاموش نگه می‌داریم
            box.classList.add('vis-none');
            box.classList.remove('is-color', 'is-art');
            layer.style.backgroundImage = '';
            return;
        }

        var tmbUrl = UT + colorKey + '.jpg';
        extractDominantColor(tmbUrl, function (rgb) {
            if (token !== _pageBackdropToken) return;
            if (!rgb) {
                box.classList.add('vis-none');
                return;
            }
            var top = 'rgba(' + rgb.r + ',' + rgb.g + ',' + rgb.b + ',0.95)';
            var mid = 'rgba(' + rgb.r + ',' + rgb.g + ',' + rgb.b + ',0.45)';
            box.classList.remove('vis-none', 'is-art');
            box.classList.add('is-color');
            layer.style.backgroundImage =
                'linear-gradient(to bottom, ' + top + ' 0%, ' + mid + ' 42%, rgba(18,18,18,0) 100%)';
            layer.style.backgroundSize = 'cover';
            layer.style.backgroundPosition = 'center top';
        });
    }

    /** منوی سایدبار: حالت row (هیرو) را ببند و محتوای #hero را خالی کن */
    function clearHeroMenu() {
        try {
            if (!MENU || !MENU.isConnected) {
                MENU = document.querySelector('.sidebar-content nav.menu') || document.querySelector('nav.menu');
            }
            if (!HERO || !HERO.isConnected) {
                HERO = document.querySelector('#hero');
            }
            if (MENU) MENU.classList.remove('row');
            if (HERO) HERO.innerHTML = '';
        } catch (err) {}
    }
    
    function beforePageClear() {
        const P = ensurePlayer();
        // ویدیو را از slot صفحه بکش بیرون تا با innerHTML از بین نرود
        rehomeVideoToPlayer();
        if (P.inlineVideo) P.inlineVideo = null;
        clearPageBackdrop();
        // با هر ناوبری (از جمله آیتم‌های خود منو) هیرو بسته شود
        clearHeroMenu();
    }

    function openPlayerShell() {
        if (!Player || !MCLN) return;
        Player.classList.remove('vis-none');
        MCLN.classList.add('vis-none');
        // در صورت نیاز player-box را هم نشان بده
        const box = document.getElementById('player-box');
        if (box) box.classList.remove('vis-none');
        try { syncPlayerOwnerVisibility(); } catch (e0) {}
        try { applyMediaStageSpin(!!GetSetting('rotatingHeader')); } catch (e) {}
        rehomeVideoToPlayer();
        
        const fsRoot = Player; // یا box اگر می‌خواهی کل player-box
        const req =
            fsRoot.requestFullscreen ||
            fsRoot.webkitRequestFullscreen ||
            fsRoot.msRequestFullscreen;
        if (req) {
            const p = req.call(fsRoot);
            if (p && p.catch) p.catch(() => {});
        }
    }
    
    function closePlayerShell() {
        if (!Player || !MCLN) return;

        // خروج از فول‌اسکرین مرورگر (اگر فعال است)
        const exit =
            document.exitFullscreen ||
            document.webkitExitFullscreen ||
            document.msExitFullscreen;
        if (exit && document.fullscreenElement) {
            exit.call(document).catch(() => {});
        }
    
        Player.classList.add('vis-none');
        MCLN.classList.remove('vis-none');
        const box = document.getElementById('player-box');
        if (box) box.classList.add('vis-none');
        try { syncPlayerOwnerVisibility(); } catch (e1) {}
    
        remountInlineVideoIfPossible();
    }
    
    if (!document._haFsChange) {
        document._haFsChange = true;
        document.addEventListener('fullscreenchange', () => {
            if (!document.fullscreenElement) {
                // فقط اگر شل ما هنوز «باز» به نظر می‌رسد
                if (Player && !Player.classList.contains('vis-none')) {
                    Player.classList.add('vis-none');
                    if (MCLN) MCLN.classList.remove('vis-none');
                    const box = document.getElementById('player-box');
                    if (box) box.classList.add('vis-none');
                    try { syncPlayerOwnerVisibility(); } catch (e2) {}
                    remountInlineVideoIfPossible();
                }
            }
        });
    }

    const LOCAL_PLAYLIST_MAX = 99;
    
    function nextLocalPlaylistId() {
        LoadProfile();
        if (!SN.playlist || typeof SN.playlist !== 'object') SN.playlist = {};
    
        const used = new Set();
        // از profile
        (SN.profile.playlist || []).forEach((id) => {
            const n = Number(id);
            if (n >= 1 && n <= LOCAL_PLAYLIST_MAX) used.add(n);
        });
        // از SN
        Object.keys(SN.playlist).forEach((k) => {
            const n = Number(k);
            if (n >= 1 && n <= LOCAL_PLAYLIST_MAX) used.add(n);
        });
    
        for (let i = 1; i <= LOCAL_PLAYLIST_MAX; i++) {
            if (!used.has(i)) return i;
        }
        return null; // پر شده
    }
    
    function slugifyPlaylistName(name) {
        return String(name || 'playlist')
            .trim()
            .toLowerCase()
            .replace(/\s+/g, '_')
            .replace(/[^\w\-]/g, '')
            .slice(0, 80) || 'playlist';
    }
    
    async function createPlaylist(name, items = []) {
        const trimmed = (name && String(name).trim()) || '';
        if (!trimmed) return null;
    
        // ---- لاگین: سرور ----
        if (SN.user?.loggedIn && SN.accessToken) {
            const j = await gja({
                a: 'create_playlist',
                name: trimmed,
                items: (items || []).map((row) => ({
                    id: row.id,
                    type: row.type || 'song'
                }))
            });
    
            if (!j || j.error) {
                if (j && j.error === 'playlist_limit') {
                    // روی سرور جا نیست؛ فقط دستگاه
                    return createLocalPlaylist(trimmed, items);
                }
                console.warn('create_playlist failed', j);
                return null;
            }
    
            const pl = await ingestPlaylistObject(j.playlist);
            SaveProfile();
            return pl;
        }
    
        // ---- مهمان: لوکال ----
        return createLocalPlaylist(trimmed, items);
    }
    
    /**
     * @param {string} name
     * @param {Array<{id, type, position?}>} [items]
     * @returns {object|null} پلی‌لیست ساخته‌شده
     */
    function createLocalPlaylist(name, items = []) {
        LoadProfile();
        if (!HAS_LOCAL) {
            console.warn('createLocalPlaylist: no localStorage');
            return null;
        }
    
        const id = nextLocalPlaylistId();
        if (id == null) {
            console.warn('createLocalPlaylist: max local playlists reached');
            return null;
        }
    
        if (!SN.playlist || typeof SN.playlist !== 'object') SN.playlist = {};
        if (!Array.isArray(SN.profile.playlist)) SN.profile.playlist = [];
    
        const timeline = (items || []).map((row, i) => ({
            id: row.id,
            type: row.type || 'song',
            position: row.position != null ? row.position : i
        }));
        timeline.sort((a, b) => a.position - b.position);
    
        let ncs = 0, ncp = 0, ncm = 0, ncv = 0, ncl = 0;
        for (const row of timeline) {
            if (row.type === 'song') ncs++;
            else if (row.type === 'podcast') ncp++;
            else if (row.type === 'musicvideo') ncm++;
            else if (row.type === 'video') ncv++;
            else if (row.type === 'live') ncl++;
        }
    
        const pl = {
            id,
            name: (name && String(name).trim()) || ('Playlist ' + id),
            url: slugifyPlaylistName(name),
            local: true,
            full: true,
            public: false,
            meta: {
                nci: timeline.length,
                ...(ncs ? { ncs } : {}),
                ...(ncp ? { ncp } : {}),
                ...(ncm ? { ncm } : {}),
                ...(ncv ? { ncv } : {}),
                ...(ncl ? { ncl } : {})
            },
            items: timeline
        };
    
        SN.playlist[id] = pl;
        if (!SN.profile.playlist.includes(id)) {
            SN.profile.playlist.push(id);
        }
        SaveProfile();
    
        return pl;
    }
    
        /** type: song | podcast | musicvideo | video | live */
    function addItemToPlaylist(playlistId, itemId, itemType) {
        LoadProfile();
        if (!SN.playlist) SN.playlist = {};
    
        const pl = SN.playlist[playlistId];
        if (!pl) return false;
    
        if (!Array.isArray(pl.items)) pl.items = [];
    
        // تکراری؟ سکوت کن
        const exists = pl.items.some(
            (row) => row.id === itemId && row.type === itemType
        );
        if (exists) return true;
    
        const position =
            pl.items.length > 0
                ? Math.max(...pl.items.map((r) => r.position || 0)) + 1
                : 0;
    
        pl.items.push({ id: itemId, type: itemType, position });
        pl.items.sort((a, b) => a.position - b.position);
    
        // شمارنده‌ها
        let ncs = 0, ncp = 0, ncm = 0, ncv = 0, ncl = 0;
        for (const row of pl.items) {
            if (row.type === 'song') ncs++;
            else if (row.type === 'podcast') ncp++;
            else if (row.type === 'musicvideo') ncm++;
            else if (row.type === 'video') ncv++;
            else if (row.type === 'live') ncl++;
        }
        pl.meta = pl.meta || {};
        pl.meta.nci = pl.items.length;
        if (ncs) pl.meta.ncs = ncs; else delete pl.meta.ncs;
        if (ncp) pl.meta.ncp = ncp; else delete pl.meta.ncp;
        if (ncm) pl.meta.ncm = ncm; else delete pl.meta.ncm;
        if (ncv) pl.meta.ncv = ncv; else delete pl.meta.ncv;
        if (ncl) pl.meta.ncl = ncl; else delete pl.meta.ncl;
    
        pl.full = true;
        SN.playlist[playlistId] = pl;
    
        // persist لوکال (و سروری که در profile است)
        if (!Array.isArray(SN.profile.playlist)) SN.profile.playlist = [];
        if (!SN.profile.playlist.includes(playlistId)) {
            SN.profile.playlist.push(playlistId);
        }
        // اگر playlistEntities داری اینجا هم آپدیت کن
        if (SN.profile.playlistEntities) {
            SN.profile.playlistEntities[playlistId] = pl;
        }
        SaveProfile();
        
        if (SN.user?.loggedIn && SN.accessToken && !pl.local) {
            const n = Number(playlistId);
            if (!(n >= 1 && n <= LOCAL_PLAYLIST_MAX)) {
                gja({
                    a: 'add_playlist_item',
                    playlist_id: playlistId,
                    id: itemId,
                    type: itemType
                }).then((j) => {
                    if (j && j.error === 'item_limit') {
                        pl.syncCapped = true;
                        persistPlaylist(pl);
                        // لوکال قبلاً اضافه شده — درست
                    }
                }).catch(() => {});
            }
        }
    
        return true;
    }
    
    /** داخل منوی Add to Playlist — نه CRGL */
    function renderPlaylistPicker(container, itemId, itemType, onPicked) {
        LoadProfile();
        const ids = SN.profile.playlist || [];
    
        if (!ids.length) {
            container.append(
                OA(document.createElement('div'), {
                    className: 'text2',
                    innerHTML: 'ابتدا یک پلی‌لیست بسازید'
                })
            );
            return;
        }
    
        const sec = OA(document.createElement('div'), {
            className: 'playlist-picker-list'
        });
    
        ids.forEach((pid) => {
            const e = SN.playlist && SN.playlist[pid];
            if (!e) return;
    
            const el = OA(document.createElement('div'), {
                className: 'track-line playlist-pick-row'
            });
    
            const art = OA(document.createElement('div'), {
                className: 'artwork ratio ratio-1x1'
            });
            art.append(OA(document.createElement('span'), { className: 'placeholder' }));
            const thumb = e.meta?.tmb;
            if (thumb) {
                art.append(OA(document.createElement('img'), { src: UT + thumb + '.jpg' }));
            }
    
            const dst = OA(document.createElement('div'), { className: 'texts' });
            const det = OA(document.createElement('div'), {
                className: 'title',
                innerHTML: e.name || ('Playlist ' + pid)
            });
            const sub = OA(document.createElement('div'), {
                className: 'text2',
                innerHTML: (e.meta?.nci || 0) + ' items'
            });
            dst.append(det, sub);
    
            el.append(art, dst);
    
            el.addEventListener('click', () => {
                addItemToPlaylist(pid, itemId, itemType);
                if (typeof onPicked === 'function') onPicked(pid);
            });
    
            sec.append(el);
        });
    
        container.append(sec);
    }
    
    function countCloudPlaylists() {
        LoadProfile();
        let n = 0;
        for (const id of SN.profile.playlist || []) {
            const pl = SN.playlist && SN.playlist[id];
            if (!pl) continue;
            const num = Number(pl.id);
            const isLocal = pl.local === true || (num >= 1 && num <= LOCAL_PLAYLIST_MAX);
            if (!isLocal) n++;
        }
        // یا از سرور: SN.playlistLimits + get؛ فعلاً شمارش غیرلوکال
        return n;
    }
    
    async function applyServerPlaylists(playlists) {
        if (!Array.isArray(playlists)) return;
        LoadProfile();
        for (const raw of playlists) {
            await ingestPlaylistObject(raw);
        }
        SaveProfile();
    }
    
    async function ingestPlaylistObject(raw) {
        if (!raw || raw.id == null) return null;
    
        const pl = await UPLS(['playlist', raw]);
        if (!pl) return null;
    
        delete pl.local;
    
        const id = pl.id;
        if (!Array.isArray(SN.profile.playlist)) SN.profile.playlist = [];
        if (!SN.profile.playlist.map(Number).includes(Number(id))) {
            SN.profile.playlist.push(id);
        }
    
        if (!SN.profile.playlistEntities) SN.profile.playlistEntities = {};
        SN.profile.playlistEntities[id] = pl;
    
        return pl;
    }

    async function SyncPlaylistsAfterLogin() {
        if (!SN.user?.loggedIn || !SN.accessToken) return { ok: false };
    
        LoadProfile();
        if (!SN.playlist) SN.playlist = {};
    
        const pulled = await gja({ a: 'get_playlists' });
        if (pulled && !pulled.error && Array.isArray(pulled.playlists)) {
            if (pulled.limits) SN.playlistLimits = pulled.limits;
            await applyServerPlaylists(pulled.playlists);
            SaveProfile();
            return { ok: true, pulled: pulled.playlists.length };
        }
    
        return { ok: false };
    }

    async function ManualSyncPlaylists() {
        if (!SN.user?.loggedIn) return false;
        if (!SN.accessToken && !(await EnsureAccessToken())) return false;

        try {
        LoadProfile();
        if (!SN.playlist) SN.playlist = {};
    
        // 1) سرور → لوکال
        const pulled = await gja({ a: 'get_playlists' });
        if (pulled && !pulled.error && Array.isArray(pulled.playlists)) {
            if (pulled.limits) SN.playlistLimits = pulled.limits;
            await applyServerPlaylists(pulled.playlists);
        }
    
        // 2) لوکال‌هایی که هنوز روی سرور نیستند
        const localPayload = [];
        for (const key of Object.keys(SN.playlist)) {
            const pl = SN.playlist[key];
            if (!pl) continue;
    
            const n = Number(pl.id);
            const isLocal = pl.local === true || (n >= 1 && n <= LOCAL_PLAYLIST_MAX);
            if (!isLocal) continue;
    
            localPayload.push({
                local_id: pl.id,
                name: pl.name || ('Playlist ' + pl.id),
                items: (pl.items || []).map((row) => ({
                    id: row.id,
                    type: row.type || 'song'
                }))
            });
        }
    
        if (!localPayload.length) {
            SaveProfile();
            return true;
        }
    
        // 3) push
        const j = await gja({
            a: 'sync_playlists',
            playlists: localPayload
        });
    
        if (!j || j.error) {
            SaveProfile();
            return false;
        }
    
        if (j.limits) SN.playlistLimits = j.limits;
    
        // 4) فقط آن‌هایی که واقعاً ساخته شدند: حذف id لوکال + ingest سرور
        const createdLocalIds = new Set();
        if (Array.isArray(j.created)) {
            for (const row of j.created) {
                const localId = row.local_id;
                const serverPl = row.playlist;
                if (localId == null || !serverPl) continue;
    
                createdLocalIds.add(Number(localId));
    
                delete SN.playlist[localId];
                SN.profile.playlist = (SN.profile.playlist || []).filter(
                    (x) => Number(x) !== Number(localId)
                );
                if (SN.profile.playlistEntities) {
                    delete SN.profile.playlistEntities[localId];
                }
    
                await ingestPlaylistObject(serverPl);
            }
        }
    
        // 5) skip شده‌ها روی دستگاه می‌مانند
        if (Array.isArray(j.skipped)) {
            for (const s of j.skipped) {
                const lid = s.local_id;
                if (lid == null || !SN.playlist[lid]) continue;
                SN.playlist[lid].local = true;
                SN.playlist[lid].cloud = false;
                if (SN.profile.playlistEntities) {
                    SN.profile.playlistEntities[lid] = SN.playlist[lid];
                }
            }
        }
    
        // 6) لیست نهایی سرور را merge کن — بدون پاک کردن همهٔ 1..99
        if (Array.isArray(j.playlists)) {
            await applyServerPlaylists(j.playlists);
        }
    
        SaveProfile();
        return true;
        } catch (err) {
            console.warn('ManualSyncPlaylists failed:', err && err.message);
            return false;
        }
    }
    
    async function ManualSyncAll(cb) {
        try {
            await ManualSyncFavorites();
            await ManualSyncPlaylists();
            await ManualSyncHistory();
            await HydrateProfileItems();
            if (cb) cb(true);
            return true;
        } catch (e) {
            console.error(e);
            if (cb) cb(false);
            return false;
        }
    }

    async function CRPP(q,T) {
        
        if (T !== 'playlist') return;
        const pl = await UPLS(['playlist', q]);
        if (!pl) {
            CRNF('Playlist not found');
            return;
        }

        // پلی‌لیست‌های لوکال ممکن است فقط شناسه Live را نگه داشته باشند؛
        // قبل از ساخت ردیف‌ها، اطلاعات کامل کانال را از مسیر resolve موجود بگیر.
        const liveIds = (pl.items || [])
            .filter((row) => row && row.type === 'live' && row.id != null)
            .map((row) => row.id);
        if (liveIds.length) await EnsureItems('live', liveIds);

        const m = pl.meta || {};
        let thumb_item = null;

        const dhc = OA(document.createElement('div'), { className: 'page-detail-header-container' });
        const dtn = OA(document.createElement('div'), { className: 'thumbail' });
        dtn.append(OA(document.createElement('span'), { className: 'placeholder', innerHTML: svg_pls }));
        const thumb = (m && m.tmb) ? m.tmb : null;
        if (thumb) {dtn.append(OA(document.createElement('img'), { src: `${UT}${thumb}.jpg` }));}
        
        const dct = OA(document.createElement('div'), { className: 'content' });
        const tlt = OA(document.createElement('div'), { className: 'title' });
        tlt.append(
            OA(document.createElement('h1'), {
                title: pl.name_fa || pl.name,
                innerHTML: pl.name || pl.name_fa
            })
        );

        const ownerLine = OA(document.createElement('div'), { className: 'artists' });
        if (pl.owner && SN.user && Number(pl.owner) === Number(SN.user.id)) {
            ownerLine.innerHTML = 'By you';
        } else if (pl.owner) {
            ownerLine.innerHTML = 'Playlist';
            // اگر بعداً نام سازنده از سرور آمد: owner_name
            if (pl.owner_name) {
                ownerLine.innerHTML = 'By ' + pl.owner_name;
            }
        }

        const dtl = OA(document.createElement('div'), { className: 'detailes' });
        if (m.des) {
            dtl.append(
                OA(document.createElement('span'), {
                    className: 'playlist-des',
                    innerHTML: m.des
                })
            );
        }
        
        const metaParts = [];
        if (m.nci > 0) metaParts.push(m.nci + (m.nci === 1 ? ' item' : ' items'));
        if (m.ncs > 0) metaParts.push(m.ncs + (m.ncs === 1 ? ' track' : ' tracks'));
        if (m.ncm > 0) metaParts.push(m.ncm + (m.ncm === 1 ? ' music video' : ' music videos'));
        if (m.ncv > 0) metaParts.push(m.ncv + (m.ncv === 1 ? ' video' : ' videos'));
        if (m.ncp > 0) metaParts.push(m.ncp + (m.ncp === 1 ? ' podcast' : ' podcasts'));
        if (m.ncl > 0) metaParts.push(m.ncl + (m.ncl === 1 ? ' live channel' : ' live channels'));
        if (metaParts.length) {
            dtl.append(
                OA(document.createElement('span'), {
                    className: 'meta-line',
                    innerHTML: metaParts.join(' · ')
                })
            );
        }
    
        dct.append(tlt, ownerLine, dtl);
        dhc.append(dtn, dct, OA(document.createElement('div'), { className: 'lyric' }));
        MCNT.append(dhc);
        
        // ---- اکشن هدر ----
        const dac = OA(document.createElement('div'), { className: 'page-detail-actions' });
        const dbp = OA(document.createElement('div'), { className: 'play-pause', innerHTML: svg_plys });
        dbp.addEventListener('click', () => {
            if (!pl.items || !pl.items.length) return;
            // از اول لیست
            setPlayQueue(pl.items, pl.items[0].id);
            // بعداً: PlayQueueAt(0)
        });
    
        const isFav = IsFavorite('playlist', pl.id);
        const dbf = OA(document.createElement('div'), {
            className: 'btn btn-model-1 focusable',
            innerHTML: isFav ? svg_fav2 : svg_fav
        });
        dbf.addEventListener('click', () => {
            dbf.innerHTML = ToggleFavorite('playlist', pl.id) ? svg_fav2 : svg_fav;
        });
    
        dac.append(dbp, dbf);
    
        if (isPlaylistOwner(pl)) {
            const ded = OA(document.createElement('div'), {
                className: 'btn btn-model-3',
                innerHTML: 'Edit'
            });
            ded.addEventListener('click', () => {
                CRBW(pl.id, 'playlist', 'edit');
            });
            dac.append(ded);
        }
    
        const dbs = OA(document.createElement('div'), {
            className: 'btn btn-model-1',
            innerHTML: svg_sha
        });
        dbs.addEventListener('click', () => {
            copyText(window.location.href, 'Playlist link copied to clipboard');
        });
    
        const morPl = OA(document.createElement('div'), {
            className: 'btn btn-model-1',
            innerHTML: svg_dot
        });
        morPl.addEventListener('click', () => {
            CRBW(pl.id, 'playlist');
        });
    
        dac.append(dbs, morPl);
        MCNT.append(dac);
    
        // ---- لیست آیتم‌ها ----
        if (!Array.isArray(pl.items) || !pl.items.length) {
            ADE();
            return;
        }
    
        const sec = OA(document.createElement('section'), {
            className: 'track-line-container m-top-1'
        });
        const isOwner = isPlaylistOwner(pl);
    
        for (const row of pl.items) {
            const type = row.type;
            let item = null;
            let itemUrl = HS;
    
            if (type === 'song') {
                item = SN.song?.[row.id];
                itemUrl = HS;
            } else if (type === 'podcast') {
                item = SN.podcast?.[row.id];
                itemUrl = HS;
            } else if (type === 'musicvideo') {
                item = SN.musicvideo?.[row.id];
                itemUrl = HV;
            } else if (type === 'video') {
                item = SN.video?.[row.id];
                itemUrl = HV;
            } else if (type === 'live') {
                item = SN.live?.[row.id];
                itemUrl = HLV;
            }
    
            if (!item) {
                console.log('CRPP: missing', type, row.id);
                continue;
            }
    
            const artistList = [];
            let primaryArtistUrl = '';
            const artistRefs = Array.isArray(item.artists) ? item.artists : [];
            artistRefs.forEach((ref) => {
                const aid = typeof ref === 'object' ? ref.id : ref;
                if (SN.artist?.[aid]) artistList.push(SN.artist[aid]);
            });
            if (artistList.length) primaryArtistUrl = artistList[0].url || '';
    
            const el = OA(document.createElement('div'), { className: 'track-line' });
    
            const itemHref = type === 'live'
                ? liveRoute(item)
                : itemUrl + item.id + '/' + primaryArtistUrl + '-' + (item.url || '');
            const ela = OA(document.createElement('a'), {
                href: itemHref
            });
            const artwork = OA(document.createElement('div'), {
                className: 'artwork ratio ratio-1x1'
            });
            artwork.append(OA(document.createElement('span'), { className: 'placeholder' }));
            let tmb = item.meta?.tmb;
            if (!tmb && artistList.length === 1) tmb = artistList[0].meta?.tmb || null;
            if (tmb) {
                thumb_item = tmb;
                artwork.append(
                    OA(document.createElement('img'), { src: `${UT}${tmb}.jpg` })
                );
            }
            ela.append(artwork);
            ela.addEventListener('mouseenter', () => UHERO(item, type));
    
            const dpl = OA(document.createElement('div'), {
                className: 'play',
                innerHTML: svg_ply
            });
            dpl._itemId = item.id;
            dpl._itemType = type || 'song';
            dpl.addEventListener('click', () => {
                setPlayQueue(pl.items, item.id);
            });
    
            const dst = OA(document.createElement('div'), { className: 'texts' });
            const det = OA(document.createElement('div'), { className: 'title' });
            const tta = OA(document.createElement('a'), {
                draggable: 'false',
                href: itemHref,
                innerHTML: item.name || ''
            });
            tta.addEventListener('mouseenter', () => UHERO(item, type));
            det.append(tta);
    
            const dt2 = OA(document.createElement('div'), {
                className: 'text2 artist artists-inline'
            });
            artistList.forEach((artistObj, j) => {
                const artL = OA(document.createElement('a'), {
                    href: HA + artistObj.id + '/' + (artistObj.url || '')
                });
                artL.append(
                    OA(document.createElement('span'), { innerHTML: artistObj.name })
                );
                artL.addEventListener('mouseenter', () => UHERO(artistObj, 'artist'));
                dt2.append(artL);
                if (j < artistList.length - 1) {
                    dt2.append(
                        OA(document.createElement('span'), { innerHTML: ' - ' })
                    );
                }
            });
            dst.append(det, dt2);
    
            const dmt = OA(document.createElement('div'), { className: 'meta' });
            dmt.append(
                OA(document.createElement('div'), {
                    className: 'date',
                    innerHTML: item.meta?.bd || item.meta?.rls || ''
                }),
                OA(document.createElement('div'), {
                    className: 'duration',
                    innerHTML: itemDurationText(item) || ''
                })
            );
    
            if (isOwner) {
                const dbr = OA(document.createElement('div'), {
                    className: 'btn btn-model-3',
                    innerHTML: 'Remove'
                });
                dbr.addEventListener('click', async () => {
                    if (removeItemFromPlaylist(pl.id, item.id, type)) {
                        await softRefreshPlaylistPage(pl.id);
                    }
                });
                dmt.append(dbr);
            }
    
            const lineParts = [ela, dpl, dst, dmt];
            const dma = OA(document.createElement('div'), { className: 'more-arrow' });
            
            if (isOwner) {
                const btnUp = OA(document.createElement('div'), {
                    className: 'more-btn',
                    innerHTML: svg_aup
                });
                btnUp.addEventListener('click', async () => {
                    if (movePlaylistItem(pl.id, item.id, type, -1)) {
                        await softRefreshPlaylistPage(pl.id);
                    }
                });
                const btnDown = OA(document.createElement('div'), {
                    className: 'more-btn',
                    innerHTML: svg_adw
                });
                btnDown.addEventListener('click', async () => {
                    if (movePlaylistItem(pl.id, item.id, type, +1)) {
                        await softRefreshPlaylistPage(pl.id);
                    }
                });
                dma.append(btnUp, btnDown);
                
            }
            lineParts.push(dma);
            
            const mor = OA(document.createElement('div'), {
                className: 'more',
                innerHTML: svg_dot
            });
            mor.addEventListener('click', () => {
                CRBW(item.id, type, null, { playlistId: pl.id });
            });
            lineParts.push(mor);
    
            el.append(...lineParts);
            sec.append(el);
        }
        
        if (thumb_item) {
            if (!thumb || thumb !== thumb_item) {
                // اگر از قبل img روی dtn هست، عوضش کن؛ وگرنه بساز
                let img = dtn.querySelector('img');
                if (!img) {
                    img = OA(document.createElement('img'), { src: UT + thumb_item + '.jpg' });
                    dtn.append(img);
                } else {
                    img.src = UT + thumb_item + '.jpg';
                }
            }
            if (!pl.meta) pl.meta = {};
            if (pl.meta.tmb !== thumb_item) {
                pl.meta.tmb = thumb_item;
                persistPlaylist(pl);
            }
        }
        
        MCNT.append(sec);
        try { UpdateAllPlayButtons(); } catch (e) {}
        ADE();
    }
    
    function findPlaylistsContainingItem(itemId, itemType) {
        LoadProfile();
        if (!SN.playlist) return [];
        const out = [];
        for (const pid of (SN.profile.playlist || [])) {
            const pl = SN.playlist[pid];
            if (!pl || !Array.isArray(pl.items)) continue;
            if (pl.items.some((r) => r.id === itemId && r.type === itemType)) {
                out.push(pid);
            }
        }
        return out;
    }
    
    function recalcPlaylistMeta(pl) {
        let ncs = 0, ncp = 0, ncm = 0, ncv = 0, ncl = 0;
        for (const row of pl.items || []) {
            if (row.type === 'song') ncs++;
            else if (row.type === 'podcast') ncp++;
            else if (row.type === 'musicvideo') ncm++;
            else if (row.type === 'video') ncv++;
            else if (row.type === 'live') ncl++;
        }
        pl.meta = pl.meta || {};
        pl.meta.nci = (pl.items || []).length;
        ncs ? (pl.meta.ncs = ncs) : delete pl.meta.ncs;
        ncp ? (pl.meta.ncp = ncp) : delete pl.meta.ncp;
        ncm ? (pl.meta.ncm = ncm) : delete pl.meta.ncm;
        ncv ? (pl.meta.ncv = ncv) : delete pl.meta.ncv;
        ncl ? (pl.meta.ncl = ncl) : delete pl.meta.ncl;
    }
    
    function persistPlaylist(pl) {
        if (!SN.playlist) SN.playlist = {};
        SN.playlist[pl.id] = pl;
        if (!SN.profile.playlistEntities) SN.profile.playlistEntities = {};
        SN.profile.playlistEntities[pl.id] = pl;
        SaveProfile();
    }
    
    /** حذف آیتم از یک پلی‌لیست */
    function removeItemFromPlaylist(playlistId, itemId, itemType) {
        LoadProfile();
        const pl = SN.playlist?.[playlistId];
        if (!pl || !Array.isArray(pl.items)) return false;
    
        const before = pl.items.length;
        pl.items = pl.items.filter(
            (r) => !(r.id === itemId && r.type === itemType)
        );
        if (pl.items.length === before) return false;
    
        // position را 0..n-1 یکدست کن
        pl.items.forEach((r, i) => { r.position = i; });
        recalcPlaylistMeta(pl);
        persistPlaylist(pl);
    
        // سرور
        const n = Number(playlistId);
        const isLocal = pl.local || (n >= 1 && n <= LOCAL_PLAYLIST_MAX);
        if (SN.user?.loggedIn && SN.accessToken && !isLocal) {
            gja({
                a: 'remove_playlist_item',
                playlist_id: playlistId,
                id: itemId,
                type: itemType
            }).catch(() => {});
        }
        return true;
    }
    
    /** جابه‌جایی پوزیشن: dir = -1 بالا، +1 پایین */
    function movePlaylistItem(playlistId, itemId, itemType, dir) {
        LoadProfile();
        const pl = SN.playlist?.[playlistId];
        if (!pl || !Array.isArray(pl.items)) return false;
    
        const idx = pl.items.findIndex(
            (r) => r.id === itemId && r.type === itemType
        );
        if (idx < 0) return false;
    
        const j = idx + dir;
        if (j < 0 || j >= pl.items.length) return false;
    
        const tmp = pl.items[idx];
        pl.items[idx] = pl.items[j];
        pl.items[j] = tmp;
        pl.items.forEach((r, i) => { r.position = i; });
        persistPlaylist(pl);
    
        pushPlaylistWindowToServer(pl);
        return true;
    }
    
    /** پنجرهٔ ابر: کل items مرتب؛ سرور خودش سقف را می‌بُرد */
    function pushPlaylistWindowToServer(pl) {
        if (!pl || !SN.user?.loggedIn || !SN.accessToken) return;
        const n = Number(pl.id);
        if (pl.local || (n >= 1 && n <= LOCAL_PLAYLIST_MAX)) return;
    
        gja({
            a: 'set_playlist_items',
            playlist_id: pl.id,
            items: (pl.items || []).map((r) => ({
                id: r.id,
                type: r.type || 'song'
            }))
        }).then((j) => {
            if (j && j.limits) SN.playlistLimits = j.limits;
            if (j && j.capped) pl.syncCapped = true;
        }).catch(() => {});
    }
    
    /** رفرش نرم صفحهٔ پلی‌لیست فعلی بدون API */
    async function softRefreshPlaylistPage(playlistId) {
        // اگر الان روی همین پلی‌لیست هستیم
        const path = location.pathname || '';
        if (!path.includes('/playlist/')) return;
        // chp بدون هل دادن تاریخچهٔ اضافه — یا همان CRPP
        MCNT.innerHTML = '';
        await CRPP(playlistId, 'playlist');
    }
    
    async function deletePlaylistCompletely(playlistId) {
        LoadProfile();
        const pl = SN.playlist?.[playlistId];
        if (!pl) return false;
    
        const n = Number(playlistId);
        const isLocal = pl.local || (n >= 1 && n <= LOCAL_PLAYLIST_MAX);
    
        // remove from Local
        delete SN.playlist[playlistId];
        SN.profile.playlist = (SN.profile.playlist || []).filter(
            (id) => Number(id) !== Number(playlistId)
        );
        if (SN.profile.playlistEntities) {
            delete SN.profile.playlistEntities[playlistId];
        }
        
        // if in favorite.playlist
        if (SN.profile.favorite?.playlist) {
            SN.profile.favorite.playlist = SN.profile.favorite.playlist.filter(
                (id) => Number(id) !== Number(playlistId)
            );
        }
        
        SaveProfile();
    
        if (SN.user?.loggedIn && SN.accessToken && !isLocal) {
            await gja({ a: 'delete_playlist', playlist_id: playlistId });
        }
    
        return true;
    }
    
    function isPlaylistOwner(pl) {
        if (!pl) return false;
    
        const n = Number(pl.id);
        if (pl.local === true || (n >= 1 && n <= LOCAL_PLAYLIST_MAX)) {
            return true;
        }
        if (pl.system) return false;
    
        if (!SN.user?.loggedIn || SN.user.id == null) return false;
        if (pl.owner == null) return false;
    
        return Number(pl.owner) === Number(SN.user.id);
    }

// =============================================
// 1. اول تابع تشخیص قابلیت
// =============================================
function canUseLocalStorage() {
  try {
    const t = '__t__';
    localStorage.setItem(t, t);
    localStorage.removeItem(t);
    return true;
  } catch (e) {
    return false;
  }
}

// =============================================
// 2. بلافاصله مقداردهی
// =============================================
const HAS_LOCAL = canUseLocalStorage();
const PROFILE_KEY = 'ha_profile';

// =============================================
// 3. بعد توابعی که از HAS_LOCAL استفاده می‌کنند
// =============================================

    function LoadProfile() {
        if (SN.profile) return SN.profile;
    
        let data = null;
        if (HAS_LOCAL) {
            try {
                const raw = localStorage.getItem(PROFILE_KEY);
                if (raw) data = JSON.parse(raw);
            } catch (e) {}
        }
    
        const emptyFavorite = {};
        for (const t of ITEM_TYPES) {
            emptyFavorite[t] = [];
        }
    
        SN.profile = {
            favorite: emptyFavorite,
            playlist: [],
            history: [],   // [{ id, type, at }]
            search: []     // ['query', ...] یا [{ q, at }]
        };
    
        if (data?.favorite) {
            for (const t of ITEM_TYPES) {
                if (Array.isArray(data.favorite[t])) {
                    SN.profile.favorite[t] = data.favorite[t];
                }
            }
        }
    
        if (!SN.playlist || typeof SN.playlist !== 'object') {
            SN.playlist = {};
        }
    
        if (data?.playlistEntities && typeof data.playlistEntities === 'object') {
            SN.profile.playlistEntities = data.playlistEntities;
            Object.keys(data.playlistEntities).forEach((id) => {
                SN.playlist[id] = data.playlistEntities[id];
            });
        } else {
            SN.profile.playlistEntities = {};
        }
    
        if (Array.isArray(data?.playlist)) {
            SN.profile.playlist = data.playlist;
        }
    
        // history: نرمال به { id, type, at }
        if (Array.isArray(data?.history)) {
            SN.profile.history = data.history
                .map((row) => {
                    if (row == null) return null;
                    if (typeof row === 'object' && row.id != null) {
                        return {
                            id: row.id,
                            type: row.type || 'song',
                            at: row.at || 0
                        };
                    }
                    // سازگاری با آرایهٔ فقط id قدیمی
                    return { id: row, type: 'song', at: 0 };
                })
                .filter(Boolean);
        }
    
        if (Array.isArray(data?.search)) {
            SN.profile.search = data.search;
        }
    
        return SN.profile;
    }
    
    function SaveProfile() {
        if (!SN.profile || !HAS_LOCAL) return;
    
        SN.profile.playlistEntities = {};
        (SN.profile.playlist || []).forEach((id) => {
            if (SN.playlist && SN.playlist[id]) {
                SN.profile.playlistEntities[id] = SN.playlist[id];
            }
        });
    
        try {
            localStorage.setItem(PROFILE_KEY, JSON.stringify(SN.profile));
        } catch (e) {
            console.warn('SaveProfile failed:', e.message);
        }
    }
    
    function pushPlayHistory(id, type) {
        if (id == null || !type) return;
        if (PLAYABLE_TYPES.indexOf(type) === -1) return;
    
        const at = Math.floor(Date.now() / 1000);
    
        LoadProfile();
        if (!Array.isArray(SN.profile.history)) SN.profile.history = [];
    
        // حذف تکراری همین id+type
        SN.profile.history = SN.profile.history.filter(
            (row) => !(Number(row.id) === Number(id) && row.type === type)
        );
    
        SN.profile.history.unshift({ id: id, type: type, at: at });
    
        // سقف ۵۰ فقط برای همین type (بقیه typeها دست نخورند)
        let countThisType = 0;
        SN.profile.history = SN.profile.history.filter((row) => {
            if (row.type !== type) return true;
            countThisType++;
            return countThisType <= HISTORY_MAX;
        });
    
        SaveProfile();
    
        // اگر لاگین است → صف ارسال
        enqueueHistoryForServer(id, type, at);
    }

    function enqueueHistoryForServer(id, type, at) {
        if (!SN.user?.loggedIn || !SN.accessToken) return;
    
        if (!SN._pendingHistory) SN._pendingHistory = [];
    
        SN._pendingHistory = SN._pendingHistory.filter(
            (r) => !(Number(r.id) === Number(id) && r.type === type)
        );
        SN._pendingHistory.push({ id: id, type: type, at: at });
    
        maybeFlushHistory(false);
    }
    
    function maybeFlushHistory(force) {
        if (!SN.user?.loggedIn || !SN.accessToken) return;
    
        const pending = SN._pendingHistory || [];
        if (!pending.length) return;
    
        const now = Date.now();
        if (!SN._lastHistoryFlushAt) SN._lastHistoryFlushAt = 0;
    
        const enoughItems = pending.length >= HISTORY_FLUSH_N;
        const enoughTime = (now - SN._lastHistoryFlushAt) >= HISTORY_FLUSH_MS;
    
        if (!force && !enoughItems && !enoughTime) return;
    
        flushPlayHistory();
    }
    
    async function flushPlayHistory() {
        const pending = SN._pendingHistory || [];
        if (!pending.length) return;
        if (SN._historyFlushing) return;
    
        SN._historyFlushing = true;
        const batch = pending.slice();
    
        try {
            const j = await gja({ a: 'sync_history', items: batch });
            if (j && !j.error) {
                SN._pendingHistory = (SN._pendingHistory || []).filter((r) => {
                    return !batch.some(
                        (b) => Number(b.id) === Number(r.id) && b.type === r.type
                    );
                });
                SN._lastHistoryFlushAt = Date.now();
            }
        } catch (e) {
            console.warn('flushPlayHistory', e);
        } finally {
            SN._historyFlushing = false;
        }
    }
    
    function startHistoryFlushTimer() {
        if (SN._historyFlushTimer) return;
        SN._historyFlushTimer = setInterval(function () {
            maybeFlushHistory(false);
        }, HISTORY_FLUSH_MS);
    }
    
    function stopHistoryFlushTimer() {
        if (SN._historyFlushTimer) {
            clearInterval(SN._historyFlushTimer);
            SN._historyFlushTimer = null;
        }
    }
    
    if (!window._haHistoryVisBound) {
        window._haHistoryVisBound = true;
        document.addEventListener('visibilitychange', function () {
            if (document.visibilityState === 'hidden') {
                maybeFlushHistory(true);
            }
        });
    }

    /** سرچ لوکال */
    function pushSearch(q) {
        q = String(q || '').trim();
        if (!q) return;
    
        LoadProfile();
        if (!Array.isArray(SN.profile.search)) SN.profile.search = [];
    
        SN.profile.search = SN.profile.search.filter(
            (x) => String(typeof x === 'object' ? x.q : x).toLowerCase() !== q.toLowerCase()
        );
        SN.profile.search.unshift(q);
        if (SN.profile.search.length > SEARCH_MAX) {
            SN.profile.search.length = SEARCH_MAX;
        }
        SaveProfile();
    }
    
    function IsFavorite(type, id) {
      LoadProfile();
      const list = SN.profile.favorite[type];
      return Array.isArray(list) && list.includes(id);
    }

    function ToggleFavorite(type, id) {
        LoadProfile();
    
        if (!SN.profile.favorite[type]) {
            SN.profile.favorite[type] = [];
        }
    
        const list = SN.profile.favorite[type];
        const index = list.indexOf(id);
        let nowFavorite;
    
        if (index === -1) {
            list.push(id);
            nowFavorite = true;
        } else {
            list.splice(index, 1);
            nowFavorite = false;
        }
    
        SaveProfile();
    
        // UI همان لحظه وضعیت جدید را دارد؛ سرور در پس‌زمینه
        if (SN.user?.loggedIn && SN.accessToken) {
            gja({
                p: type,
                a: nowFavorite ? 'fav_add' : 'fav_remove',
                q: [id]
            }).catch(err => {
                console.warn('favorite sync failed:', type, id, err.message);
            });
        }
    
        return nowFavorite; // boolean برای UI
    }
    
    async function syncFavoriteToServer(type, id, isAdd) {
        try {
            await gja({
                p: type,
                a: isAdd ? 'fav_add' : 'fav_remove',
                q: [id]
            });
        } catch (err) {
            console.warn('syncFavoriteToServer failed:', type, id, err.message);
        }
    }

    function rollbackFavorite(type, id, wasAdd) {
        LoadProfile();
        const list = SN.profile.favorite[type] || [];
        const index = list.indexOf(id);
    
        if (wasAdd && index !== -1) {
            list.splice(index, 1);
        } else if (!wasAdd && index === -1) {
            list.push(id);
        }
    
        SaveProfile();
    }

    async function fetchServerFavorites() {
        if (!SN.user?.loggedIn) return null;
        if (!SN.accessToken && !(await EnsureAccessToken())) return null;
        try {
            const j = await gja({ a: 'get_favorites' });
            return j?.favorites || null;
        } catch (err) {
            console.warn('fetchServerFavorites failed:', err.message);
            return null;
        }
    }
    
    async function SoftPullFavorites() {
        if (!SN.user?.loggedIn) return;
        if (!SN.accessToken && !(await EnsureAccessToken())) return;
    
        const serverFav = await fetchServerFavorites();
        if (serverFav) {
            mergeServerFavoritesIntoLocal(serverFav);
        }
    }
    
    function mergeServerFavoritesIntoLocal(serverFav) {
        LoadProfile();
        if (!serverFav) return 0;
    
        let added = 0;
        const types = Object.keys(SN.profile.favorite);
    
        for (const type of types) {
            const serverList = Array.isArray(serverFav[type]) ? serverFav[type] : [];
            if (!SN.profile.favorite[type]) SN.profile.favorite[type] = [];
    
            for (const id of serverList) {
                if (!SN.profile.favorite[type].includes(id)) {
                    SN.profile.favorite[type].push(id);
                    added++;
                }
            }
        }
    
        if (added > 0) SaveProfile();
        return added;
    }
    
    function findLocalOnlyFavorites(serverFav) {
        LoadProfile();
        const localOnly = {};
        let count = 0;
    
        const types = Object.keys(SN.profile.favorite);
        for (const type of types) {
            const localList = SN.profile.favorite[type] || [];
            const serverList = Array.isArray(serverFav?.[type]) ? serverFav[type] : [];
            const only = localList.filter(id => !serverList.includes(id));
            if (only.length) {
                localOnly[type] = only;
                count += only.length;
            }
        }
    
        return { localOnly, count };
    }
    
    async function pushLocalFavoritesToServer(items) {
        try {
            const j = await gja({
                a: 'sync_favorites',
                items: items || SN.profile.favorite
            });
    
            // لیست نهایی سرور را دوباره روی لوکال بنشین
            if (j?.favorites) {
                mergeServerFavoritesIntoLocal(j.favorites);
            }
            return j;
        } catch (err) {
            console.warn('pushLocalFavoritesToServer failed:', err.message);
            return null;
        }
    }
    
    /**
     * بعد از لاگین صدا بزن
     */
    async function SyncFavoritesAfterLogin() {
        if (!SN.user?.loggedIn || !SN.accessToken) return;
    
        const serverFav = await fetchServerFavorites();
        if (!serverFav) return;
    
        // 1) سرور → لوکال
        mergeServerFavoritesIntoLocal(serverFav);
    
        // 2) لوکال‌هایی که سرور ندارد
        const { localOnly, count } = findLocalOnlyFavorites(serverFav);
    
        if (count > 0) {
            ShowFavoriteSyncSheet(count, localOnly);
        }
    }
    
    async function ManualSyncFavorites() {
        if (!SN.user?.loggedIn) return false;
        if (!SN.accessToken && !(await EnsureAccessToken())) return false;

        try {
            const serverFav = await fetchServerFavorites();
            if (serverFav) {
                mergeServerFavoritesIntoLocal(serverFav);
            }
            LoadProfile();
            const j = await pushLocalFavoritesToServer(SN.profile.favorite || {});
            return !!j;
        } catch (err) {
            console.warn('ManualSyncFavorites failed:', err && err.message);
            return false;
        }
    }

    async function userAction(localFirst, serverPayload) {
        const localResult = localFirst ? localFirst() : null;
    
        // مهمان → فقط لوکال
        if (!SN.user?.loggedIn || !SN.accessToken) {
            return { ok: true, local: localResult, server: null, offline: true };
        }
    
        try {
            const j = await gja(serverPayload);
            return { ok: true, local: localResult, server: j, offline: false };
        } catch (err) {
            console.warn('userAction failed:', err.message);
            return { ok: false, local: localResult, server: null, offline: false, error: err.message };
        }
    }

    async function ToggleLike(id, type) {
        try {
            const j = await gja({ p: type, a: 'like', q: [id] });
            return j;
        } catch (err) {
            console.warn('ToggleLike failed:', type, id, err.message);
            return null;
        }
    }

    function hasLocalDataToSync() {
        LoadProfile();
    
        // فاوریت لوکال
        let hasFav = false;
        const fav = SN.profile?.favorite || {};
        for (const t of ITEM_TYPES || Object.keys(fav)) {
            if (Array.isArray(fav[t]) && fav[t].length) {
                hasFav = true;
                break;
            }
        }
    
        // پلی‌لیست لوکال (id 1..99 یا local:true)
        let hasPl = false;
        const ids = SN.profile?.playlist || [];
        for (const id of ids) {
            const n = Number(id);
            const pl = SN.playlist?.[id];
            if (pl?.local || (n >= 1 && n <= (LOCAL_PLAYLIST_MAX || 99))) {
                hasPl = true;
                break;
            }
        }
    
        return hasFav || hasPl;
    }

    async function CRSR(q = '', a = 1) {
        if (!SN.search || typeof SN.search !== 'object' || Array.isArray(SN.search)) {
            SN.search = {};
        }
    
        q = String(q || '').trim();
    
        function hasContent(key) {
            return (
                SN.search[key] &&
                Array.isArray(SN.search[key]) &&
                SN.search[key].length > 0
            );
        }
    
        function renderRecentSearches() {
            LoadProfile();
            const list = Array.isArray(SN.profile.search) ? SN.profile.search : [];
            if (!list.length) return;
    
            const hed = OA(document.createElement('div'), {
                className: 'section-header m-top-1'
            });
            hed.append(
                OA(document.createElement('h2'), {
                    className: 'title',
                    innerHTML: 'Recent Searches'
                })
            );
            MCNT.append(hed);
    
            const box = OA(document.createElement('div'), {
                className: 'search-recent m-top-1'
            });
    
            list.forEach((item) => {
                const term = typeof item === 'object' ? (item.q || '') : String(item);
                if (!term) return;
    
                const btn = OA(document.createElement('div'), {
                    className: 'btn btn-model-3 focusable search-recent-item',
                    innerHTML: term
                });
                btn.addEventListener('click', () => {
                    chp(HSR + encodeURIComponent(term));
                });
                box.append(btn);
            });
    
            MCNT.append(box);
        }
    
        function renderUI() {
            const dsc = OA(document.createElement('div'), { className: 'search-container m-top-1' });
            const dcc = OA(document.createElement('div'), { className: 'content' });
            dsc.append(dcc);
    
            const dci = OA(document.createElement('div'), { className: 'icon', innerHTML: svg_src });
            const dsf = OA(document.createElement('form'));
    
            const ifs = OA(document.createElement('input'), {
                className: 'input',
                type: 'text',
                id: 'search',
                maxlength: 100,
                placeholder: 'Search songs, artists, albums ...',
                autocorrect: 'off',
                autocapitalize: 'off',
                spellcheck: 'false',
                value: q || (SN.search.q || '')
            });
    
            dsf.append(ifs);
    
            // جلوگیری از رفرش فرم
            dsf.addEventListener('submit', (ev) => {
                ev.preventDefault();
                const v = ifs.value.trim();
                if (v) chp(HSR + encodeURIComponent(v));
            });
    
            const dsb = OA(document.createElement('button'), {
                className: 'clear btn btn-model-2',
                type: 'submit',
                innerHTML: svg_sfb
            });
    
            dcc.append(dci, dsf, dsb);
            MCNT.append(dsc);
    
            // بدون کوئری → فقط recent
            if (!q) {
                renderRecentSearches();
                ADE();
                return;
            }
    
            if (SN.search.q) {
                const srd = OA(document.createElement('div'), { className: 'page-header m-top-1' });
                const srh = OA(document.createElement('h1'), {
                    className: 'title',
                    innerHTML: 'Search results for "' + SN.search.q + '"'
                });
                srd.append(srh);
                MCNT.append(srd);
            }
    
            const searchTypes = [
                {
                    key: 'songs',
                    tabKey: 'tracks',
                    label: 'Tracks',
                    renderResult: () => CRSC(SN.search.songs, 'song'),
                    renderAll: () => CRGL(SN.search.songs, 'song')
                },
                {
                    key: 'musicvideos',
                    tabKey: 'musicvideos',
                    label: 'Music Videos',
                    renderResult: () => CRSC(SN.search.musicvideos, 'musicvideo'),
                    renderAll: () => { const n = CRGC(SN.search.musicvideos, 'musicvideo'); if (n) MCNT.appendChild(n); }
                },
                {
                    key: 'artists',
                    tabKey: 'artists',
                    label: 'Artists',
                    renderResult: () => CRSC(SN.search.artists, 'artist'),
                    renderAll: () => { const n = CRGC(SN.search.artists, 'artist'); if (n) MCNT.appendChild(n); }
                },
                {
                    key: 'podcasts',
                    tabKey: 'podcasts',
                    label: 'Podcasts',
                    renderResult: () => CRSC(SN.search.podcasts, 'podcast'),
                    renderAll: () => CRGL(SN.search.podcasts, 'podcast')
                },
                {
                    key: 'albums',
                    tabKey: 'albums',
                    label: 'Albums',
                    renderResult: () => CRSC(SN.search.albums, 'album'),
                    renderAll: () => { const n = CRGC(SN.search.albums, 'album'); if (n) MCNT.appendChild(n); }
                },
                {
                    key: 'playlists',
                    tabKey: 'playlists',
                    label: 'Playlists',
                    renderResult: () => CRSC(SN.search.playlists, 'playlist'),
                    renderAll: () => { const n = CRGC(SN.search.playlists, 'playlist'); if (n) MCNT.appendChild(n); }
                },
                {
                    key: 'videos',
                    tabKey: 'videos',
                    label: 'Videos',
                    renderResult: () => CRSC(SN.search.videos, 'video'),
                    renderAll: () => { const n = CRGC(SN.search.videos, 'video'); if (n) MCNT.appendChild(n); }
                }
            ];
    
            const availableTypes = searchTypes.filter((type) => hasContent(type.key));
    
            if (availableTypes.length === 0) {
                const der = OA(document.createElement('div'), { className: 'error-message-container' });
                der.append(
                    OA(document.createElement('div'), {
                        className: 'text1 m-top-1-5',
                        innerHTML: 'No Found!'
                    }),
                    OA(document.createElement('div'), {
                        className: 'text2',
                        innerHTML: 'It is better to use short words and letters and numbers.'
                    })
                );
                MCNT.append(der);
                ADE();
                return;
            }
    
            const requestedType = availableTypes.find((type) => type.tabKey == a);
            const effectiveTab = requestedType ? a : 1;
    
            const hed = OA(document.createElement('div'), { className: 'main-tabs' });
    
            hed.append(
                OA(document.createElement('a'), {
                    className: 'item' + (effectiveTab == 1 ? ' active' : ''),
                    href: HSR + encodeURIComponent(q),
                    innerHTML: 'Result'
                })
            );
    
            availableTypes.forEach((type) => {
                hed.append(
                    OA(document.createElement('a'), {
                        className: 'item' + (effectiveTab == type.tabKey ? ' active' : ''),
                        href: HSR + encodeURIComponent(q) + '/' + type.tabKey,
                        innerHTML: type.label
                    })
                );
            });
    
            MCNT.append(hed);
    
            if (effectiveTab == 1) {
                availableTypes.forEach((type) => {
                    const sh = OA(document.createElement('div'), {
                        className: 'section-header m-top-3'
                    });
                    sh.append(
                        OA(document.createElement('h2'), {
                            className: 'title',
                            innerHTML: type.label
                        })
                    );
                    MCNT.append(sh);
                    type.renderResult();
                });
            } else {
                const selectedType = availableTypes.find((type) => type.tabKey == effectiveTab);
                if (selectedType) selectedType.renderAll();
            }
    
            ADE();
        }
    
        // ---- بدون کوئری ----
        if (!q) {
            renderUI();
            return;
        }
    
        // ---- کش ----
        if (SN.search.q === q) {
            pushSearch(q); // حتی از recent
            renderUI();
            return;
        }
    
        try {
            await gjs(['search', q]);
            if (!SN.search || SN.search.q !== q) return;
    
            pushSearch(q); // ثبت در SN.profile.search + local
            renderUI();
        } catch (error) {
            console.error('CRSR: search failed:', error);
        }
    }
    
    async function gsa(q) {
 
        try {
            const res = await fetch(HP+'?_qjs=adm&q='+q);
            if (!res.ok) {
              throw new Error(`Response status: ${response.status}`);
            }
            const jd = await res.json();

            if(jd.ok==true){
                SN['add']=jd;
                if(SN.add.add_artist=='success' || SN.add.add_album=='success' || SN.add.add==true){CRAD();}
            }
            console.log(SN);

        } catch (error) {
            console.error(error.message);
        }

    }
    
    async function CRAD(qs){
        
        (self._next.add = self._next.add || {});
        const e = SN.add;

        console.log(qs);console.log(self._next);
        
        MCNT.innerHTML = '';
    
        const dhc = OA(document.createElement("div"), {className: "page-detail-header-container"});        
        const edt = OA(document.createElement("div"), {className: "editor-container"});
        const err = OA(document.createElement("span"), {className: "error", innerHTML: (e.err || '')});

        dhc.append(edt);
    
        const dsf = OA(document.createElement("form"));
        
        const df1 = OA(document.createElement("div"), {className: "input-container"});
        const ian = OA(document.createElement("input"), {className: "input" ,type: "text",id:"artist" ,value:(e.artist || '') ,maxlength: 150, placeholder:"Artist", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        const sar = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Artist"});
        const sr1 = OA(document.createElement("span"), {className: "artist_serach true_false" });        
        df1.append(ian,sar,sr1);
        
        const baa = OA(document.createElement("span"), {className: "clear btn btn-model-2" ,innerHTML: "Add", id:"add_artist"});

        dsf.append(df1,baa);
        
        const drt = OA(document.createElement("div"), {className: "artist vis-none"});
        const df2 = OA(document.createElement("div"), {className: "input-container"});
        const iaf = OA(document.createElement("input"), {className: "input" ,type: "text",id:"artist_fa" ,value:(e.artist_fa || '') ,maxlength: 150, placeholder:"Artist Farsi Name", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        const saf = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Artist Farsi Name"});
        df2.append(iaf,saf);
        
        const df3 = OA(document.createElement("div"), {className: "input-container"});
        const iat = OA(document.createElement("input"), {className: "input" ,type: "text",id:"artist_thumb" ,value:(e.artist_thumb || '') , placeholder:"Thumb of Artist", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        const sat = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Thumb of Artist"});
        const sim = OA(document.createElement("span"), {className: "true_false"});  
        const svi = OA(document.createElement("svg"), {className: "placeholder", id:"img_artist_thumb", width: 48, });
        const ima = OA(document.createElement("img"), {className: "placeholder", id:"img_artist_thumb", width: 52, src:"/thumb/remove-image.svg"});
        sim.append(ima);
        df3.append(iat,sat,sim);
    
        const df4 = OA(document.createElement("div"), {className: "input-container"});
        const iab = OA(document.createElement("input"), {className: "input" ,type: "date",id:"artist_bd" ,value:(e.artist_bd || '') });
        const abd = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Birthday"});
        df4.append(iab,abd);
        
        const df5 = OA(document.createElement("div"), {className: "input-container"});
        const aac = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Action:"});
        const aca = OA(document.createElement("select"), {className: "input" ,id:"atrist_act"});
        const ap1 = OA(document.createElement("option"), {className: "placeholder",value: 1, innerHTML: "Normal",selected: (e.song_act==1)?"selected":''});
        const ap2 = OA(document.createElement("option"), {className: "placeholder",value: 2, innerHTML: "Farsi" ,selected: (e.song_act==2)?"selected":''});
        const ap3 = OA(document.createElement("option"), {className: "placeholder",value: 3, innerHTML: "Under" ,selected: (e.song_act==2)?"selected":''});
        const ap4 = OA(document.createElement("option"), {className: "placeholder",value: 4, innerHTML: "World" ,selected: (e.song_act==3)?"selected":''});
        aca.append(ap1,ap2,ap3,ap4);
        df5.append(aca,aac);
    
        const asb = OA(document.createElement("button"), {className: "clear btn btn-model-2", innerHTML: "Add New Artist", id:"sub_artist", type: "submit", value:"Submit"});
        drt.append(df2,df3,df4,df5,asb);
        dsf.append(drt);
    
        const dlm = OA(document.createElement("div"), {className: "album vis-none"});
        const df6 = OA(document.createElement("div"), {className: "input-container"});
        const iln = OA(document.createElement("input"), {className: "input" ,type: "text",id:"album" ,value:(e.album || '') ,maxlength: 150, placeholder:"Album Or Single", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        const dtl = OA(document.createElement("datalist"), {className: "editor-label",id:"albumlist"}); 
        const sln = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Album:"});
        const ilc = OA(document.createElement("input"), {className: "checkmark vis-none" ,type: "checkbox",id:"single" });
        const sr2 = OA(document.createElement("label"), {className: "artist_serach true_false", htmlFor:"single", innerHTML: "Single" });  
        df6.append(iln,dtl,sln,ilc,sr2);
        
        const bla = OA(document.createElement("span"), {className: "clear btn btn-model-2" ,innerHTML: "Add", id:"add_album"});
        dlm.append(df6,bla);
        
        const dlt = OA(document.createElement("div"), {className: "album_add vis-none"});
        const df16 = OA(document.createElement("div"), {className: "input-container"});
        const ilf = OA(document.createElement("input"), {className: "input" ,type: "text",id:"album_fa" ,value:(e.album_fa || '') ,maxlength: 150, placeholder:"Album Farsi Name", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        const slf = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Album Farsi Name"});
        df16.append(ilf,slf);
        
        const df17 = OA(document.createElement("div"), {className: "input-container"});        
        const lst = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Thumb of Album:"});
        const ilt = OA(document.createElement("input"), {className: "input" ,type: "text",id:"album_thumb" ,value:(e.album_thumb || '') , placeholder:"Thumb of Album", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        const sp6 = OA(document.createElement("span"), {className: "true_false"});
        const iml = OA(document.createElement("img"), {className: "placeholder", id:"img_album_thumb", width: 52, src:"/thumb/remove-image.svg"});
        sp6.append(iml);
        df17.append(ilt,lst,sp6);
        
        const df18 = OA(document.createElement("div"), {className: "input-container"});
        const lbd = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Create Date:"});
        const ilb = OA(document.createElement("input"), {className: "input" ,type: "date",id:"album_rd" ,value:(e.album_rd || '') ,maxlength: 150, placeholder:"Create Date", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        df18.append(ilb,lbd);
        
        const alb = OA(document.createElement("button"), {className: "clear btn btn-model-2", innerHTML: "Add New Album", id:"sub_album", type: "submit", value:"Submit"});
        
        dlt.append(df16,df17,df18,alb);
        dlm.append(dlt);
        
        const df7 = OA(document.createElement("div"), {className: "input-container track_num vis-none"});
        const slt = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Track Number:"});
        const int = OA(document.createElement("input"), {className: "input" ,type: "text",id:"track_num" ,value:(e.album || '') , placeholder:"Track Number", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        df7.append(int,slt);

        dlm.append(df7);
        
        dsf.append(dlm);
        
        const dsg = OA(document.createElement("div"), {className: "song vis-none"});

        const df8 = OA(document.createElement("div"), {className: "input-container"});
        const ssn = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Song Name:"});
        const isn = OA(document.createElement("input"), {className: "input" ,type: "text",id:"song" ,value:(e.song || '') ,placeholder:"Song Name", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        df8.append(isn,ssn);
       
        const df9 = OA(document.createElement("div"), {className: "input-container"});         
        const ssf = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Song Name Fa: "});
        const isf = OA(document.createElement("input"), {className: "input" ,type: "text",id:"song_fa" ,value:(e.song_fa || '') , placeholder:"Song Name Fa", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        df9.append(isf,ssf);
       
        const df10 = OA(document.createElement("div"), {className: "input-container"});        
        const sst = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Thumb of Song:"});
        const ist = OA(document.createElement("input"), {className: "input" ,type: "text",id:"song_thumb" ,value:(e.song_thumb || '') , placeholder:"Thumb of Song", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        const sp1 = OA(document.createElement("span"), {className: "true_false"});
        const imt = OA(document.createElement("img"), {className: "placeholder", id:"img_song_thumb", width: 52, src:"/thumb/remove-image.svg"});
        sp1.append(imt);
        df10.append(ist,sst,sp1);
        

        
        const df11 = OA(document.createElement("div"), {className: "input-container"});
        const sfu = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Song File:"});
        const isu = OA(document.createElement("input"), {className: "input" ,type: "text",id:"song_file" ,value:(e.song_file || '') ,placeholder:"Song File", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        df11.append(isu,sfu);
  
        const asr = OA(document.createElement("audio"), {className: "input" ,id:"song_audio"});
        
        const df12 = OA(document.createElement("div"), {className: "input-container"});
        const sfc = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Copy In Host:"});
        const isc = OA(document.createElement("input"), {className: "vis-none" ,type: "checkbox",id:"song_copy"});
        const lb3 = OA(document.createElement("label"), {className: "artist_serach true_false", htmlFor:"song_copy", innerHTML: "Copy To Host" });  
        df12.append(isc,lb3,sfc);

        const df13 = OA(document.createElement("div"), {className: "input-container"});
        const sbd = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Create Date:"});
        const isb = OA(document.createElement("input"), {className: "input" ,type: "date",id:"song_rd" ,value:(e.song_rd || '') ,maxlength: 150, placeholder:"Create Date", autocorrect:"off", autocapitalize:"off", spellcheck:"false"});
        df13.append(isb,sbd);

        const df14 = OA(document.createElement("div"), {className: "input-container"});     
        const sac = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Action:"});
        const act = OA(document.createElement("select"), {className: "input" ,id:"song_act"});
        const op1 = OA(document.createElement("option"), {className: "placeholder",value: 1, innerHTML: "Normal",selected: (e.song_act==1)?"selected":''});
        const op2 = OA(document.createElement("option"), {className: "placeholder",value: 2, innerHTML: "Farsi" ,selected: (e.song_act==2)?"selected":''});
        const op3 = OA(document.createElement("option"), {className: "placeholder",value: 3, innerHTML: "World" ,selected: (e.song_act==3)?"selected":''});
        act.append(op1,op2,op3);
        df14.append(act,sac);

        const df15 = OA(document.createElement("div"), {className: "input-container"});       
        const sbt = OA(document.createElement("label"), {className: "editor-label", innerHTML: "Bitrate:"});
        const bit = OA(document.createElement("select"), {className: "input" ,id:"song_bit"});
        const bt1 = OA(document.createElement("option"), {className: "placeholder",value: 128, innerHTML: "128",selected: (e.song_bit==128)?"selected":''});
        const bt2 = OA(document.createElement("option"), {className: "placeholder",value: 320, innerHTML: "320" ,selected: (e.song_bit==320)?"selected":''});
        bit.append(bt1,bt2);
        df15.append(bit,sbt);
        dsg.append(df8,df9,df10,df11,asr,df12,df13,df14,df15);  
        const fsb = OA(document.createElement("button"), {className: "clear btn btn-model-2", innerHTML: "Add Song", id:"add_song", type: "submit", value:"Submit"});
        dsg.append(fsb,err);
        
        dsf.append(dsg);
        edt.append(dsf);

        const tmp = OA(document.createElement("div"), {className: "temp_song vis-none"});
        const pis = OA(document.createElement("img"), {className: "placeholder", id:"img_artist_thumb", width: 52, src:"/thumb/"+e.thumb+".jpg"});
        const aan = OA(document.createElement("a"), {className: "placeholder", innerHTML: e.artist ,href:(e.artist)?HA+e.artist.replace(' ','_'):''});
        const asn = OA(document.createElement("a"), {className: "placeholder", innerHTML: e.song , href:(e.song)?HS+e.artist.replace(" ", "_")+"-"+e.song.replace(" ", "_"):''});
        const ast = OA(document.createElement("audio"), {className: "input" ,id:"temp_audio",controls:'controls' ,src:e.song_file });
        const bns = OA(document.createElement("span"), {className: "clear btn btn-model-2" ,innerHTML: "Add New", id:"add_new"});

        tmp.append(pis,pis,aan,asn,ast,bns);  
        
        dhc.append(tmp);        
        MCNT.append(dhc);        

        ////
        let QS = {};
        var CAS = document.querySelector(".temp_song");
        
        var ADF = document.querySelector(".editor-container form");
        const ERR = ADF.querySelector(".error");
        const ART = ADF.querySelector("#artist");
        const SR1 = ADF.querySelector(".artist_serach");
        const AAT = ADF.querySelector(".artist");
        const BBA = ADF.querySelector("#add_artist");
        
        const BLA = ADF.querySelector("#add_album");
        const DLA = ADF.querySelector(".album_add");
        const SUL = ADF.querySelector("#sub_album");
    
        const LBM = ADF.querySelector(".album");
        const DTL = ADF.querySelector("#albumlist");
        const LCS = ADF.querySelector("#single");
        const LBI = ADF.querySelector("#album");
        const TNU = ADF.querySelector(".track_num");
        const SNG = ADF.querySelector(".song");
        const LCP = ADF.querySelector("#song_copy");
        
        const BNS = document.querySelector("#add_new");
    
        ART.addEventListener("input", async (e) => {
            QS.artist = ART.value;
            QS.id_artist=false;
            await gsa(encodeURIComponent(JSON.stringify(QS)));
            if(SN.add.id_artist==true){
                (BBA.classList.contains("vis-none"))?'':BBA.classList.add("vis-none");
                (LBM.classList.contains("vis-none"))?LBM.classList.remove("vis-none"):'';
                SR1.innerHTML = svg_tru;
                CRTALS();
            }else{
                (BBA.classList.contains("vis-none"))?BBA.classList.remove("vis-none"):'';
                (LBM.classList.contains("vis-none"))?'':LBM.classList.add("vis-none");
                (SNG.classList.contains("vis-none"))?'':SNG.classList.add("vis-none");
                SR1.innerHTML = '';
            }

            
            //ART.disabled = "disabled";
        }, false);

        BNS.addEventListener("click", (e) => {
            for (const prop of Object.getOwnPropertyNames(SN.add)) {
              delete SN.add[prop];
            }
            CRAD();
        }, false);
        
        BBA.addEventListener("click", (e) => {
            AAT.classList.remove("vis-none");
            BBA.classList.add("vis-none");
            QS.add_artist = true;
        }, false);
        
        BLA.addEventListener("click", (e) => {
            DLA.classList.remove("vis-none");
            BLA.classList.add("vis-none");
            
        }, false);  
        
        SUL.addEventListener("click", (e) => {
            QS.add_album = true;
        }, false);
 
        LCS.addEventListener("change", (e) => {
            (LCS.checked == true)?(SNG.classList.remove("vis-none"),QS.album='0',LBI.value=''):SNG.classList.add("vis-none");
            (LCS.checked == true && BLA.classList.contains("vis-none"))?'':BLA.classList.add("vis-none");
            (LCS.checked == true && DLA.classList.contains("vis-none"))?'':DLA.classList.add("vis-none");
        }, false);
    
        LBI.addEventListener("input", async (e) => {
            LCS.checked = false;
            (SNG.classList.contains("vis-none"))?'':SNG.classList.add("vis-none");
            QS.album = LBI.value;
            await gsa(encodeURIComponent(JSON.stringify(QS)));
            if(SN.add.id_album==true){
                (BLA.classList.contains("vis-none"))?'':BLA.classList.add("vis-none");
                (DLA.classList.contains("vis-none"))?'':DLA.classList.add("vis-none");
                (TNU.classList.contains("vis-none"))?TNU.classList.remove("vis-none"):'';
                (SNG.classList.contains("vis-none"))?SNG.classList.remove("vis-none"):'';
                //SR1.innerHTML = svg_tru;
                CRTALS();
            }else{
                (BLA.classList.contains("vis-none"))?BLA.classList.remove("vis-none"):'';
                (DLA.classList.contains("vis-none"))?'':BLA.classList.add("vis-none");
                (TNU.classList.contains("vis-none"))?'':TNU.classList.add("vis-none");
                (SNG.classList.contains("vis-none"))?'':SNG.classList.add("vis-none");
                //SR1.innerHTML = '';
            }
        }, false);
        
        const STA = ADF.querySelector("#artist_thumb");
        STA.addEventListener("focusout", (e) => {
            const IMS = ADF.querySelector("#img_artist_thumb");
            IMS.src = (STA.value)?STA.value:'https://cdn.hamrahang.ir/thumb/remove-image.svg';
        }, false);
        
        const STL = ADF.querySelector("#album_thumb");
        STL.addEventListener("focusout", (e) => {
            const IMS = ADF.querySelector("#img_album_thumb");
            IMS.src = (STL.value)?STL.value:'https://cdn.hamrahang.ir/thumb/remove-image.svg';
        }, false);
        
        const STB = ADF.querySelector("#song_thumb");
        STB.addEventListener("focusout", (e) => {
            const IMS = ADF.querySelector("#img_song_thumb");
            IMS.src = (STB.value)?STB.value:'https://cdn.hamrahang.ir/thumb/remove-image.svg';
        }, false);

        const SFL = ADF.querySelector("#song_file");
        SFL.addEventListener("focusout", (e) => {
            const AUD = ADF.querySelector("#song_audio");
            (SFL.value)?(AUD.src = SFL.value,
            AUD.controls = 'controls'):
            (AUD.src = '',AUD.controls = '');
        }, false);
    
        ADF.addEventListener("submit",  (e) => { e.preventDefault();GET_IN(ADF); }, false);
    
        async function GET_IN(f) {
            
            let ari = f.querySelectorAll("input");
            let asi = f.querySelectorAll("select");
            let abs = f.querySelectorAll("button");
            
            await abs.forEach((e) =>{
                e.classList.add("vis-none");
            });
            await ari.forEach((e) =>{
                QS[e.id] = e.value;
            });
            await asi.forEach((e) =>{
                QS[e.id] = e.value;
            });
            QS['single'] = (LCS.checked == true)?true:false;
            QS['song_copy'] = (LCP.checked == true)?true:false;
            
            console.log(QS);
            ADF.append(spn_lrg);
            await gsa(encodeURIComponent(JSON.stringify(QS)));
            if(SN.add.ok==true){
                await abs.forEach((e) =>{
                    e.classList.remove("vis-none");
                });
                CRTM(SN.add.err);
                ADF.removeChild(spn_lrg);
            }
        }

        function CRTALS(l){
            if(SN.add.album_list){
                LBI.setAttribute('list', 'albumlist');
                SN.add.album_list.forEach((e) =>{
                    const opl = OA(document.createElement("option"), {className: "" ,value:e.name });
                    DTL.append(opl);
                });
            }
        }

        if(SN.add.id_artist==true){
                (BBA.classList.contains("vis-none"))?'':BBA.classList.add("vis-none");
                (LBM.classList.contains("vis-none"))?LBM.classList.remove("vis-none"):'';
                SR1.innerHTML = svg_tru;
                CRTALS();
        }        

        if(SN.add.single=='on'){
            SNG.classList.remove("vis-none");
            LCS.checked = true;
        }
        
        if(SN.add.add==true){
            ADF.classList.add("vis-none");
            CAS.classList.remove("vis-none");
        }
        

    }

    /**
     * CRPL — ساخت UI شل پلیر (#player-box)
     * media elements (vply/aply) در HTML می‌مانند؛ chrome از اینجا ساخته می‌شود.
     */
    /** CRSB — ساخت سایدبار (زودتر از پلیر؛ فقط DOM لازم دارد) */
    /** CRTB — topbar: back/logo/forward + search */
    /** CRMP — minimize player bar (بدون id روی دکمه‌ها؛ artwork فقط placeholder تا تامب باشد) */
    /** CRMX — maximum-player-wrapper (موبایل + کیو + لیریک؛ بدون id اضافی روی دکمه‌ها) */
    /** CRDX — maximum-player-desktop */
    function CRDX() {
        const root = document.querySelector('.maximum-player-desktop');
        if (!root || root._haBuilt) return;
        root._haBuilt = true;
        root.innerHTML = '';
        if (!root.classList.contains('vis-none')) root.classList.add('vis-none');

        const ico = {
            sng: typeof svg_sng !== 'undefined' ? svg_sng : '',
            playc: typeof svg_playc !== 'undefined' ? svg_playc : '',
            heart: typeof svg_heart !== 'undefined' ? svg_heart : '',
            shf: typeof svg_shf !== 'undefined' ? svg_shf : '',
            prv: typeof svg_prv !== 'undefined' ? svg_prv : '',
            ply: typeof svg_ply !== 'undefined' ? svg_ply : '',
            nxt: typeof svg_nxt !== 'undefined' ? svg_nxt : '',
            rpti: typeof svg_rpti !== 'undefined' ? svg_rpti : '',
            list: typeof svg_list !== 'undefined' ? svg_list : '',
            lrc: typeof svg_lrc !== 'undefined' ? svg_lrc : ''
        };

        // playing-track
        const pt = OA(document.createElement('div'), { className: 'playing-track' });
        const art = OA(document.createElement('div'), { className: 'artwork player-art-spin' });
        art.append(OA(document.createElement('span'), { className: 'placeholder', innerHTML: ico.sng }));
        const det1 = OA(document.createElement('div'), { className: 'details' });
        det1.append(
            OA(document.createElement('div'), { className: 'text1' }),
            OA(document.createElement('div'), { className: 'text2' })
        );
        const pl = OA(document.createElement('div'), { className: 'plays-likes' });
        const plays = OA(document.createElement('div'), { className: 'plays' });
        plays.append(
            OA(document.createElement('span'), { innerHTML: ico.playc }),
            OA(document.createElement('span'), { className: 'plays-count' })
        );
        const likes = OA(document.createElement('div'), { className: 'likes' });
        likes.append(
            OA(document.createElement('span'), { innerHTML: ico.heart }),
            OA(document.createElement('span'), { className: 'likes-count' })
        );
        pl.append(plays, likes);
        det1.append(pl);
        pt.append(art, det1);

        // controll
        const ctrl = OA(document.createElement('div'), { className: 'controll' });
        const seek = OA(document.createElement('div'), { className: 'seekbar' });
        seek.append(OA(document.createElement('input'), {
            type: 'range', className: 'form-range', min: '0', max: '100', step: '0.1'
        }));
        const btns = OA(document.createElement('div'), { className: 'buttons' });
        const curWrap = document.createElement('div');
        curWrap.append(OA(document.createElement('span'), { className: 'current-time', innerHTML: '00:00' }));
        const b0 = OA(document.createElement('div'), { className: 'button' });
        b0.append(OA(document.createElement('span'), { innerHTML: ico.shf }));
        const b1 = OA(document.createElement('div'), { className: 'button', innerHTML: ico.prv });
        const b2 = OA(document.createElement('div'), { className: 'button play-pause' });
        b2.append(
            OA(document.createElement('span'), { innerHTML: ico.ply }),
            OA(document.createElement('i'), { className: 'wlap' })
        );
        const b3 = OA(document.createElement('div'), { className: 'button', innerHTML: ico.nxt });
        const b4 = OA(document.createElement('div'), { className: 'button' });
        b4.append(OA(document.createElement('span'), { innerHTML: ico.rpti }));
        const durWrap = document.createElement('div');
        durWrap.append(OA(document.createElement('span'), { className: 'duration', innerHTML: '00:00' }));
        btns.append(curWrap, b0, b1, b2, b3, b4, durWrap);
        ctrl.append(seek, btns);

        // details actions
        const det2 = OA(document.createElement('div'), { className: 'details' });
        const rowA = OA(document.createElement('div'), { className: 'buttons' });
        rowA.append(
            OA(document.createElement('div'), { className: 'button', innerHTML: ico.list + ' PlayList' }),
            OA(document.createElement('div'), { className: 'button', innerHTML: ico.lrc + ' Lyrics' })
        );
        const rowB = OA(document.createElement('div'), { className: 'buttons' });
        rowB.append(
            OA(document.createElement('div'), { className: 'button', innerHTML: svg_fsc + ' Full SC' }),
            OA(document.createElement('div'), { className: 'button', innerHTML: svg_off + ' Close' })
        );
        det2.append(rowA, rowB);

        // owner — تامب انر سورس در حال پخش (مثل دانلود)
        const owner = OA(document.createElement('div'), { className: 'owner' });
        const ownerThumb = OA(document.createElement('div'), { className: 'owner-thumb' });
        ownerThumb.append(
            OA(document.createElement('span'), {
                className: 'placeholder',
                innerHTML: typeof svg_dons !== 'undefined' ? svg_dons : ''
            })
        );
        owner.append(ownerThumb);

        root.append(pt, ctrl, det2, owner);
    }

    /** CRFT — main footer */
    function CRFT() {
        const root = document.querySelector('footer.main-footer') || document.querySelector('.main-footer');
        if (!root || root._haBuilt) return;
        root._haBuilt = true;
        root.innerHTML = '';
        const social = OA(document.createElement('div'), { className: 'social-media' });
        social.append(
            OA(document.createElement('a'), {
                href: 'tg://HamrahangBot/Play',
                target: '_blank',
                rel: 'noopener noreferrer',
                innerHTML: typeof svg_tg !== 'undefined' ? svg_tg : ''
            }),
            OA(document.createElement('a'), {
                href: 'https://instagram.com/hamrahang',
                target: '_blank',
                rel: 'noopener noreferrer',
                innerHTML: typeof svg_ig !== 'undefined' ? svg_ig : ''
            })
        );
        social.children[0].setAttribute('aria-label', 'Telegram');
        social.children[1].setAttribute('aria-label', 'Instagram');
        const links = OA(document.createElement('div'), { className: 'links' });
        [
            ['https://hamrahang.ir/app', 'Download App'],
            ['https://hamrahang.ir/privacy-policy', 'Privacy Policy'],
            ['https://hamrahang.ir/terms-of-use', 'Terms of Use'],
            ['https://hamrahang.ir/help', 'Help'],
            ['https://hamrahang.ir/contact', 'Contact']
        ].forEach(function (pair) {
            links.append(OA(document.createElement('a'), {
                href: pair[0],
                target: '_blank',
                rel: 'noopener noreferrer',
                innerHTML: pair[1]
            }));
        });
        const owner = OA(document.createElement('div'), { className: 'owner' });
        owner.append(OA(document.createElement('span'), {
            innerHTML: '@ 2024 <a href="/">Hamrahang</a>, Moments Music Service.'
        }));
        root.append(social, links, owner);
    }

    /** CRNB — mobile bottom navbar */
    function CRNB() {
        const root = document.querySelector('.navbar-m');
        if (!root || root._haBuilt) return;
        root._haBuilt = true;
        root.innerHTML = '';
        const nav = OA(document.createElement('nav'), { className: 'menu' });
        const items = [
            { href: '/', label: 'Home', icon: typeof svg_home !== 'undefined' ? svg_home : '', labeled: true },
            { href: HLV, label: 'Live', icon: typeof svg_liv !== 'undefined' ? svg_liv : '', labeled: true },
            { href: '/search', label: 'Search', icon: typeof svg_srh !== 'undefined' ? svg_srh : '', labeled: true },
            { href: '/library', label: 'Library', icon: typeof svg_lib !== 'undefined' ? svg_lib : '', labeled: false },
            { href: '/setting/account', label: 'Account', icon: typeof svg_acc !== 'undefined' ? svg_acc : '', labeled: true }
        ];
        const path = (location.pathname || '/').replace(/\/+$/, '') || '/';
        items.forEach(function (it) {
            const a = OA(document.createElement('a'), { className: 'item', href: it.href });
            if (it.labeled) {
                a.append(
                    OA(document.createElement('span'), { innerHTML: it.icon || '' }),
                    OA(document.createElement('span'), { className: 'label', innerHTML: it.label })
                );
            } else {
                a.innerHTML = (it.icon || '') + '<span>' + it.label + '</span>';
            }
            const ih = (it.href || '/').replace(/\/+$/, '') || '/';
            if (ih === path || (ih !== '/' && path.indexOf(ih) === 0)) a.classList.add('active');
            nav.append(a);
        });
        root.append(nav);
    }

    function CRMX() {
        const root = document.querySelector('.maximum-player-wrapper');
        if (!root || root._haBuilt) return;
        root._haBuilt = true;
        root.innerHTML = '';

        const S = function (name, fallback) {
            try {
                if (typeof window[name] !== 'undefined') return window[name];
            } catch (e) {}
            // svg_* are local vars in IIFE — use eval-free map via arguments.callee scope: pass as direct refs
            return fallback || '';
        };
        // در اسکوپ IIFE مستقیم از varها استفاده می‌کنیم:
        const ico = {
            minz: typeof svg_minz !== 'undefined' ? svg_minz : '',
            sng: typeof svg_sng !== 'undefined' ? svg_sng : '',
            playc: typeof svg_playc !== 'undefined' ? svg_playc : '',
            heart: typeof svg_heart !== 'undefined' ? svg_heart : '',
            shf: typeof svg_shf !== 'undefined' ? svg_shf : '',
            prv: typeof svg_prv !== 'undefined' ? svg_prv : '',
            ply: typeof svg_ply !== 'undefined' ? svg_ply : '',
            nxt: typeof svg_nxt !== 'undefined' ? svg_nxt : '',
            rpti: typeof svg_rpti !== 'undefined' ? svg_rpti : '',
            plus: typeof svg_plus !== 'undefined' ? svg_plus : '',
            userp: typeof svg_userp !== 'undefined' ? svg_userp : '',
            list: typeof svg_list !== 'undefined' ? svg_list : '',
            dons: typeof svg_dons !== 'undefined' ? svg_dons : '',
            share2: typeof svg_share2 !== 'undefined' ? svg_share2 : '',
            dash: typeof svg_dash !== 'undefined' ? svg_dash : ''
        };

        const scrollArea = OA(document.createElement('div'), { className: 'maximum-player-scroll-area' });
        const scrollInner = document.createElement('div');
        scrollInner.setAttribute('style', 'width:100%;overflow: hidden !important;display: flex;align-items: stretch !important;flex-direction: row !important;flex-wrap: nowrap !important;scroll-behavior: auto !important;position: relative; overflow-y: scroll !important;overflow-x: hidden !important; scrollbar-width: none !important;');

        const container = OA(document.createElement('div'), { className: 'maximum-player-container' });

        // ---- mobile ----
        const mobile = OA(document.createElement('div'), { className: 'maximum-player-mobile' });
        const minClose = OA(document.createElement('div'), { className: 'minimize-close' });
        const minBtn = OA(document.createElement('div'), {
            className: 'minimize',
            title: 'Minimize',
            innerHTML: ico.minz
        });
        minClose.append(minBtn);

        const art = OA(document.createElement('div'), { className: 'artwork ratio ratio-1x1 player-art-spin' });
        art.append(OA(document.createElement('span'), {
            className: 'placeholder',
            innerHTML: ico.sng
        }));
        // بدون img خالی — setArtworkEl اضافه می‌کند

        const ptl = OA(document.createElement('div'), { className: 'plays-texts-likes' });
        const plays = OA(document.createElement('div'), { className: 'plays' });
        plays.append(
            OA(document.createElement('span'), { innerHTML: ico.playc }),
            OA(document.createElement('span'), { className: 'plays-count' })
        );
        const texts = OA(document.createElement('div'), { className: 'texts' });
        const t1 = OA(document.createElement('span'), { className: 'text1' });
        const t2 = OA(document.createElement('span'), { className: 'text2' });
        t2.append(document.createElement('small'));
        texts.append(t1, t2);
        const likes = OA(document.createElement('div'), { className: 'likes' });
        likes.append(
            OA(document.createElement('span'), { innerHTML: ico.heart }),
            OA(document.createElement('span'), { className: 'likes-count' })
        );
        ptl.append(plays, texts, likes);

        const seek = OA(document.createElement('div'), { className: 'seekbar' });
        const range = OA(document.createElement('input'), {
            type: 'range',
            className: 'form-range',
            min: '0',
            max: '100',
            step: '0.1'
        });
        seek.append(range);

        const times = OA(document.createElement('div'), { className: 'times' });
        times.append(document.createElement('span'), document.createElement('span'));

        // ردیف ۱: repeat | prev | play | next | shuffle  (بدون id)
        const row1 = OA(document.createElement('div'), { className: 'buttons m-top-1' });
        const bRep = OA(document.createElement('div'), { className: 'button' });
        bRep.append(OA(document.createElement('span'), { innerHTML: ico.shf }));
        const bPrv = OA(document.createElement('div'), { className: 'button', innerHTML: ico.prv });
        const bPlay = OA(document.createElement('div'), { className: 'button play-pause' });
        bPlay.append(
            OA(document.createElement('span'), { innerHTML: ico.ply }),
            OA(document.createElement('i'), { className: 'wlap' })
        );
        const bNxt = OA(document.createElement('div'), { className: 'button', innerHTML: ico.nxt });
        const bShuf = OA(document.createElement('div'), { className: 'button' });
        bShuf.append(OA(document.createElement('span'), { innerHTML: ico.rpti }));
        row1.append(bRep, bPrv, bPlay, bNxt, bShuf);

        // ردیف ۲: plus | artist | lyrics | download | share
        const row2 = OA(document.createElement('div'), { className: 'buttons m-top-1' });
        [
            ico.plus,
            ico.userp,
            ico.list,
            ico.dons,
            ico.share2
        ].forEach(function (svg) {
            row2.append(OA(document.createElement('div'), { className: 'button', innerHTML: svg }));
        });

        mobile.append(minClose, art, ptl, seek, times, row1, row2);

        // ---- mini-lyric ----
        const miniLyc = OA(document.createElement('div'), {
            id: 'mini-lyric',
            className: 'mini-lyric vis-none',
            title: 'Lyrics'
        });

        // ---- queue ----
        const queue = OA(document.createElement('div'), { className: 'maximum-player-queue' });
        const qHead = OA(document.createElement('div'), { className: 'header' });
        const qTitle = OA(document.createElement('div'), { className: 'title', innerHTML: 'Next Playing (0)' });
        const qBtns = OA(document.createElement('div'), { className: 'buttons' });
        qBtns.append(OA(document.createElement('div'), {
            className: 'button',
            title: 'Minimize',
            innerHTML: ico.dash
        }));
        qHead.append(qTitle, qBtns);
        const qList = OA(document.createElement('div'), { className: 'track-line-queue-container' });
        queue.append(qHead, qList);

        // ---- lyrics panel ----
        const lyr = OA(document.createElement('div'), {
            id: 'maximum-player-lyrics',
            className: 'maximum-player-lyrics vis-none'
        });
        const lyrHead = OA(document.createElement('div'), { className: 'header' });
        const rowMain = OA(document.createElement('div'), { className: 'header-row header-row-main' });
        rowMain.append(
            OA(document.createElement('div'), { id: 'max-lyrics-title', className: 'title' }),
            (function () {
                const btns = OA(document.createElement('div'), { className: 'buttons' });
                btns.append(OA(document.createElement('div'), {
                    id: 'max-lyrics-minimize',
                    className: 'button',
                    title: 'Minimize',
                    innerHTML: ico.dash
                }));
                return btns;
            })()
        );
        const rowTools = OA(document.createElement('div'), { className: 'header-row header-row-tools' });
        const slider = OA(document.createElement('div'), { className: 'lyric-size-slider', title: 'Font size' });
        const sizeInp = OA(document.createElement('input'), {
            type: 'range',
            id: 'max-lyrics-size',
            min: '12',
            max: '32',
            step: '1',
            value: '16'
        });
        slider.append(
            OA(document.createElement('span'), { className: 'lz-lab', innerHTML: 'S' }),
            sizeInp,
            OA(document.createElement('span'), { className: 'lz-lab', innerHTML: 'XL' })
        );
        const fonts = OA(document.createElement('div'), { id: 'max-lyrics-fonts', className: 'lyric-font-keys' });
        ['f1', 'f2', 'f3', 'f4'].forEach(function (f, i) {
            const fb = OA(document.createElement('div'), {
                className: 'fs-btn',
                innerHTML: 'F' + (i + 1)
            });
            fb.setAttribute('data-font', f);
            fb.setAttribute('title', 'Font ' + (i + 1));
            fonts.append(fb);
        });
        rowTools.append(slider, fonts);
        lyrHead.append(rowMain, rowTools);
        const lyrBody = OA(document.createElement('div'), {
            id: 'max-lyrics-body',
            className: 'max-lyrics-body ha-lyric-skin'
        });
        lyrBody.setAttribute('data-ha-lyric-skin', '1');
        lyr.append(lyrHead, lyrBody);

        container.append(mobile, miniLyc, queue, lyr);
        scrollInner.append(container);
        scrollArea.append(scrollInner);
        root.append(scrollArea);
    }

    function CRMP() {
        const root = document.querySelector('.minimize-player-wrapper');
        if (!root || root._haBuilt) return;
        root._haBuilt = true;
        root.innerHTML = '';

        const seek = OA(document.createElement('div'), { className: 'seekbar' });

        // artwork: فقط placeholder — img را setArtworkEl وقتی تامب هست اضافه می‌کند
        const art = OA(document.createElement('div'), { className: 'artwork player-art-spin' });
        art.append(OA(document.createElement('span'), {
            className: 'placeholder',
            innerHTML: typeof svg_sng !== 'undefined' ? svg_sng : ''
        }));

        const texts = OA(document.createElement('div'), { className: 'texts' });
        texts.append(
            OA(document.createElement('div'), { className: 'text1' }),
            OA(document.createElement('div'), { className: 'text2' })
        );

        // دکمه‌ها بدون id — ترتیب ثابت: prev | play | next | close
        const bPrev = OA(document.createElement('div'), {
            className: 'button',
            innerHTML: typeof svg_prv !== 'undefined' ? svg_prv : ''
        });
        const bPlay = OA(document.createElement('div'), {
            className: 'button',
            innerHTML: (typeof svg_ply !== 'undefined' ? svg_ply : '') + '<i class="wlap"></i>'
        });
        const bNext = OA(document.createElement('div'), {
            className: 'button',
            innerHTML: typeof svg_nxt !== 'undefined' ? svg_nxt : ''
        });
        const bClose = OA(document.createElement('div'), {
            className: 'button',
            title: 'Close',
            innerHTML: typeof svg_cls !== 'undefined' ? svg_cls : ''
        });

        root.append(seek, art, texts, bPrev, bPlay, bNext, bClose);
    }

    function CRTB() {
        const top = document.querySelector('.topbar-container');
        if (!top || top._haBuilt) return;
        top._haBuilt = true;

        let nav = top.querySelector('.desktop-navigation');
        if (!nav) {
            nav = OA(document.createElement('div'), { className: 'desktop-navigation' });
            top.append(nav);
        }
        nav.innerHTML = '';

        const back = OA(document.createElement('div'), {
            className: 'back',
            title: 'Back',
            innerHTML: typeof svg_bak !== 'undefined' ? svg_bak : ''
        });
        const logo = OA(document.createElement('a'), {
            className: 'logo-container-m',
            href: '/',
            innerHTML: typeof svg_logo !== 'undefined' ? svg_logo : ''
        });
        logo.setAttribute('aria-label', 'Hamrahang Web Player');
        const forward = OA(document.createElement('div'), {
            className: 'forward',
            title: 'Forward',
            innerHTML: typeof svg_fwd !== 'undefined' ? svg_fwd : ''
        });
        nav.append(back, logo, forward);

        // search
        let oldSearch = top.querySelector('.search-container');
        if (oldSearch) oldSearch.remove();
        const sc = OA(document.createElement('div'), { className: 'search-container' });
        const content = OA(document.createElement('div'), { className: 'content' });
        const icon = OA(document.createElement('div'), {
            className: 'icon',
            innerHTML: typeof svg_srh2 !== 'undefined' ? svg_srh2 : (typeof svg_srh !== 'undefined' ? svg_srh : '')
        });
        const form = document.createElement('form');
        const input = OA(document.createElement('input'), {
            className: 'input',
            type: 'text',
            name: 'search',
            placeholder: 'Search songs, artists, albums ...',
            maxLength: 100,
            spellcheck: false
        });
        input.setAttribute('autocorrect', 'off');
        input.setAttribute('autocapitalize', 'off');
        form.append(input);
        const clearBtn = OA(document.createElement('button'), {
            type: 'button',
            className: 'clear btn btn-model-2',
            innerHTML: typeof svg_fwd !== 'undefined' ? svg_fwd : ''
        });
        content.append(icon, form, clearBtn);
        sc.append(content);
        top.append(sc);

        // history buttons (جایگزین اسکریپت زودرس که قبل از build null بود)
        back.addEventListener('click', function () { window.history.back(); });
        forward.addEventListener('click', function () { window.history.forward(); });
        try {
            if (typeof BTNback !== 'undefined') BTNback = back;
            if (typeof BTNforward !== 'undefined') BTNforward = forward;
        } catch (e) {}

        // bind search
        try { if (typeof FSRC === 'function') FSRC(); } catch (e) {}
    }

    function CRSB() {
        const root = document.querySelector('.sidebar-content');
        if (!root || root._haBuilt) return;
        root._haBuilt = true;
        root.innerHTML = '';

        const logo = OA(document.createElement('a'), {
            className: 'logo-container',
            href: '/',
            innerHTML: typeof svg_logo !== 'undefined' ? svg_logo : ''
        });
        logo.setAttribute('aria-label', 'Hamrahang Web Player');

        const nav = OA(document.createElement('nav'), { className: 'menu' });
        const items = [
            { href: '/', label: 'Home', icon: typeof svg_home !== 'undefined' ? svg_home : '' },
            { href: HLV, label: 'Live', icon: typeof svg_liv !== 'undefined' ? svg_liv : '' },
            { href: '/search', label: 'Search', icon: typeof svg_srh !== 'undefined' ? svg_srh : '' },
            { href: '/events', label: 'Events', icon: typeof svg_evt !== 'undefined' ? svg_evt : '' },
            { href: '/library', label: 'Library', icon: typeof svg_lib !== 'undefined' ? svg_lib : '' },
            { href: '/setting/account', label: 'Account', icon: typeof svg_acc !== 'undefined' ? svg_acc : '' }
        ];
        const path = (location.pathname || '/').replace(/\/+$/, '') || '/';
        items.forEach((it) => {
            const wrap = document.createElement('div');
            const a = OA(document.createElement('a'), {
                className: 'item',
                href: it.href,
                innerHTML: (it.icon || '') + '<span>' + it.label + '</span>'
            });
            const ih = (it.href || '/').replace(/\/+$/, '') || '/';
            if (ih === path || (ih !== '/' && path.indexOf(ih) === 0)) {
                a.classList.add('active');
            } else if (ih === '/' && path === '/') {
                a.classList.add('active');
            }
            wrap.append(a);
            nav.append(wrap);
        });

        const hero = OA(document.createElement('div'), { id: 'hero' });

        const links = OA(document.createElement('div'), { className: 'links' });
        [
            { href: 'https://hamrahang.ir/privacy-policy', label: 'Privacy Policy' },
            { href: 'https://hamrahang.ir/terms-of-use', label: 'Terms of Use' },
            { href: 'https://hamrahang.ir/contact', label: 'Contact' },
            { href: 'https://hamrahang.ir/help', label: 'Help' },
            { href: 'https://hamrahang.ir', label: 'Download App' }
        ].forEach((l) => {
            links.append(OA(document.createElement('a'), {
                href: l.href,
                target: '_blank',
                rel: 'noopener noreferrer',
                innerHTML: l.label
            }));
        });

        const owner = OA(document.createElement('div'), { className: 'owner' });
        owner.append(OA(document.createElement('span'), {
            innerHTML: '@ 2025 <a href="/">Hamrahang</a>'
        }));

        root.append(logo, nav, hero, links, owner);

        // رفرش رفرنس‌های سراسری منو/هیرو
        try {
            MENU = nav;
            HERO = hero;
        } catch (e) {}
        
        nav.addEventListener('mouseenter', function () {
            clearHeroMenu();
        });
    }

    function CRPL() {
        const playerRoot = document.getElementById('player');
        const box = document.getElementById('player-box');
        if (!playerRoot || !box) return;
        if (playerRoot._crplBuilt) return;
        playerRoot._crplBuilt = true;

        // media-stage (audio / video-without-picture)
        let stage = document.getElementById('media-stage');
        if (!stage) {
            stage = OA(document.createElement('div'), { id: 'media-stage', className: 'media-stage detailes-container vis-none' });
            const stageBg = OA(document.createElement('div'), { id: 'stage-bg', className: 'stage-bg' });
            const det = OA(document.createElement('div'), { id: 'detailes-container' });
            const texts = OA(document.createElement('div'), { className: 'texts media-stage-title-wrap' });
            texts.append(OA(document.createElement('h1'), { id: 'media-stage-title', className: 'text1' }));
            const hdr = OA(document.createElement('div'), {
                id: 'header-container',
                className: 'page-detail-header-container media-stage-header'
            });
            const thumbWrap = OA(document.createElement('div'), { className: 'thumbail' });
            const stageThumb = OA(document.createElement('img'), {
                id: 'media-stage-thumb',
                className: 'ratio ratio-1x1 vis-none',
                alt: ''
            });
            thumbWrap.append(stageThumb);
            
            const artistBox = OA(document.createElement('div'), {
                id: 'media-stage-artists',
                className: 'media-stage-artists'
            });
            const aboutBox = OA(document.createElement('div'), {
                id: 'media-stage-about',
                className: 'media-stage-about'
            });
            hdr.append(thumbWrap, artistBox, aboutBox);
            det.append(texts, hdr);
            const plBox = OA(document.createElement('div'), {
                id: 'media-stage-lyric',
                className: 'playlist-container media-stage-lyric ha-lyric-skin'
            });
            plBox.setAttribute('data-ha-lyric-skin', '1');
            
            stage.append(stageBg, det);
            
            playerRoot.insertBefore(stage, box);
            playerRoot.insertBefore(plBox, box);
        }

        // لایه تامب انر فول‌اسکرین — قبل از player-box؛ فقط تصویر (بدون placeholder)
        let playerOwner = document.getElementById('player-owner');
        if (!playerOwner) {
            playerOwner = OA(document.createElement('div'), {
                id: 'player-owner',
                className: 'player-owner vis-none'
            });
            playerRoot.insertBefore(playerOwner, box);
        }

        box.innerHTML = '';

        const backdrop = OA(document.createElement('div'), { className: 'backdrop', id: 'backdrop' });

        // head
        const head = OA(document.createElement('div'), { className: 'player-head' });
        const headLeft = OA(document.createElement('div'), { className: 'head-left' });
        const backBtn = OA(document.createElement('div'), {
            className: 'back btn',
            id: 'BackToHome',
            title: 'Back',
            innerHTML: '<span>' + svg_bak + '</span>'
        });
        headLeft.append(backBtn);
        head.append(headLeft);

        const floatBtn = OA(document.createElement('div'), { id: 'float-btn', className: 'float-btn' });
        floatBtn.style.display = 'none';
        const nextFloat = OA(document.createElement('div'), { id: 'next-btn', className: 'float-btn next-float-btn' });
        nextFloat.style.display = 'none';

        // progress
        const progress = OA(document.createElement('div'), { className: 'player-progress' });
        progress.append(
            OA(document.createElement('span'), { className: 'current-time', innerHTML: '00:00' }),
            OA(document.createElement('div'), {
                className: 'seekbar',
                id: 'main-progress',
                innerHTML: '<input type="range" class="form-range" min="0" max="100" step="0.1">'
            }),
            OA(document.createElement('span'), { className: 'duration', innerHTML: '00:00' })
        );

        // footer
        const footer = OA(document.createElement('div'), { className: 'player-footer' });

        // left settings: queue / subtitle / lyric
        const setLeft = OA(document.createElement('div'), { className: 'player-setting' });
        const btnStg = OA(document.createElement('div'), {
            id: 'player-settings-btn', className: 'btn', title: 'Settings', innerHTML: svg_stg
        });
        const btnQueue = OA(document.createElement('div'), {
            id: 'playlist', className: 'g-30 btn', title: 'Queue', innerHTML: svg_pls
        });
        const btnLyr = OA(document.createElement('div'), {
            id: 'lyric', className: 'g-31 btn vis-none', title: 'Lyrics', innerHTML: svg_lrc
        });
        setLeft.append(btnStg,btnQueue,btnLyr);

        // center controls
        const control = OA(document.createElement('div'), { className: 'player-control' });
        const btnPrev = OA(document.createElement('div'), { id: 'prev', className: 'btn play-prev', title: 'Previous', innerHTML: svg_prv });
        const btnBw10 = OA(document.createElement('div'), { id: 'backward-10', className: 'btn', title: '-10s', innerHTML: svg_bw10 });
        const btnPlay = OA(document.createElement('div'), {
            id: 'play', className: 'play-pause btn', title: 'Play/Pause',
            innerHTML: svg_plys + '<i class="wlap"></i>'
        });
        const btnFw10 = OA(document.createElement('div'), {
            id: 'forward-10', className: 'btn', title: '+10s', innerHTML: svg_fw10
        });
        const btnNext = OA(document.createElement('div'), {
            id: 'next', className: 'btn play-next', title: 'Next', innerHTML: svg_nxt
        });
        control.append(btnPrev, btnBw10, btnPlay, btnFw10, btnNext);

        // right: repeat / shuffle / sources / settings
        const setRight = OA(document.createElement('div'), { className: 'player-setting' });
        const btnRep = OA(document.createElement('div'), {
            id: 'repeat', className: 'repeat btn', title: 'Repeat', innerHTML: svg_rep
        });
        const btnShuf = OA(document.createElement('div'), {
            id: 'shuffle', className: 'btn btn-shuffle', title: 'Shuffle', innerHTML: svg_shfo
        });
        const btnSrc = OA(document.createElement('div'), {
            id: 'player-sources-btn', className: 'btn', title: 'Sources', innerHTML: svg_dsk
        });
        setRight.append(btnRep, btnShuf, btnSrc);

        footer.append(setLeft, control, setRight);

        const timer = OA(document.createElement('div'), { id: 'timer' });

        // in-shell panel (settings / sources)
        const panel = OA(document.createElement('div'), {
            id: 'player-panel',
            className: 'player-panel'
        });
        const panelHead = OA(document.createElement('div'), { className: 'player-panel-head' });
        panelHead.append(
            OA(document.createElement('div'), {
                id: 'player-panel-title',
                className: 'title',
                innerHTML: 'Player settings'
            })
        );
        const panelClose = OA(document.createElement('div'), {
            className: 'close btn',
            title: 'Close',
            innerHTML: svg_bak
        });
        panelHead.append(panelClose);
        const panelTabs = OA(document.createElement('div'), { className: 'player-panel-tabs' });
        const tabSet = OA(document.createElement('div'), {
            className: 'tab active',
            innerHTML: 'Settings'
        });
        tabSet.setAttribute('data-mode', 'settings');
        const tabQue = OA(document.createElement('div'), {
            className: 'tab',
            innerHTML: 'Playlist'
        });
        tabQue.setAttribute('data-mode', 'queue');
        const tabLyr = OA(document.createElement('div'), {
            className: 'tab',
            innerHTML: 'Lyrics'
        });
        tabLyr.setAttribute('data-mode', 'lyrics');
        const tabSrc = OA(document.createElement('div'), {
            className: 'tab',
            innerHTML: 'Sources'
        });
        tabSrc.setAttribute('data-mode', 'sources');
        panelTabs.append(tabSet, tabQue, tabLyr, tabSrc);
        const panelBody = OA(document.createElement('div'), { id: 'player-panel-body' });
        panel.append(panelHead, panelTabs, panelBody);

        box.append(backdrop, head, floatBtn, nextFloat, progress, footer, timer, panel);

        // transport اصلی (play/prev/next/repeat/shuffle) فقط در InitMediaPlayers با wireOnce
        // جلوگیری از double-fire روی play/pause
        btnBw10.addEventListener('click', () => seekRelative(-10));
        btnFw10.addEventListener('click', () => seekRelative(10));
        btnStg.addEventListener('click', () => openPlayerSettings());
        btnSrc.addEventListener('click', () => openPlayerSources());
        panelClose.addEventListener('click', () => closePlayerPanel());
        tabSet.addEventListener('click', () => openPlayerPanel('settings'));
        tabQue.addEventListener('click', () => openPlayerPanel('queue'));
        tabLyr.addEventListener('click', () => openPlayerPanel('lyrics'));
        tabSrc.addEventListener('click', () => openPlayerPanel('sources'));
        btnQueue.addEventListener('click', () => openPlayerPanel('queue'));
        btnLyr.addEventListener('click', () => {
            openPlayerPanel('lyrics');
            revealPlayerControls();
        });

        // controls auto-hide / reveal — روی کل #player (ویدیو + media-stage + شل)
        if (!playerRoot._haControlsReveal) {
            playerRoot._haControlsReveal = true;
            const onReveal = (ev) => {
                if (ev && ev.target && ev.target.closest && ev.target.closest('#player-panel')) return;
                revealPlayerControls();
            };
            playerRoot.addEventListener('click', onReveal);
            playerRoot.addEventListener('mousemove', onReveal);
            playerRoot.addEventListener('touchstart', onReveal, { passive: true });
        }

        // apply saved UI prefs
        applyMediaStageSpin(!!GetSetting('rotatingHeader'));
        applyLyricSkin();
        wireMaxLyricsTools();
        applyPlayerLyricsVisibility();
        armPlayerControlsHide();
    }

    function seekRelative(sec) {
        const media = GetActiveMediaElement();
        if (!media || !Number.isFinite(media.duration)) return;
        let t = (media.currentTime || 0) + sec;
        if (t < 0) t = 0;
        if (t > media.duration) t = media.duration;
        try { media.currentTime = t; } catch (e) {}
    }

    function openPlayerSettings() {
        openPlayerPanel('settings');
    }

    function openPlayerSources() {
        openPlayerPanel('sources');
    }

    function closePlayerPanel() {
        const panel = document.getElementById('player-panel');
        if (panel) panel.classList.remove('is-open');
        const P = ensurePlayer();
        P._playerPanelMode = null;
        armPlayerControlsHide();
    }

    function openPlayerPanel(mode) {
        const panel = document.getElementById('player-panel');
        const body = document.getElementById('player-panel-body');
        const title = document.getElementById('player-panel-title');
        if (!panel || !body) return;
        const P = ensurePlayer();
        P._playerPanelMode = mode || 'settings';
        // وقتی پنل باز است کنترلر محو نشود
        const box = document.getElementById('player-box');
        if (box) box.classList.remove('controls-hidden');
        if (P._controlsHideTimer) {
            clearTimeout(P._controlsHideTimer);
            P._controlsHideTimer = null;
        }
        // tabs active
        panel.querySelectorAll('.player-panel-tabs .tab').forEach((t) => {
            t.classList.toggle('active', t.getAttribute('data-mode') === mode);
        });
        body.innerHTML = '';
        if (mode === 'sources') {
            if (title) title.innerHTML = 'Sources';
            renderPlayerSourcesPanel(body);
        } else if (mode === 'queue') {
            const n = (P.queue || []).length;
            if (title) title.innerHTML = 'Next Playing (' + n + ')';
            renderPlayerQueuePanel(body);
        } else if (mode === 'lyrics') {
            if (title) title.innerHTML = 'Lyrics';
            renderPlayerLyricsPanel(body);
        } else {
            if (title) title.innerHTML = 'Player settings';
            renderPlayerSettingsPanel(body);
        }
        panel.classList.add('is-open');
    }

    function renderPlayerQueuePanel(body) {
        const list = OA(document.createElement('div'), { className: 'player-queue-list' });
        body.append(list);
        renderQueueItems(list, { compact: true });
    }

    /** ردیف لیریک هم‌سبک سورس‌ها: شماره|آیکون · کد دوحرفی · نام کامل */
    function buildLyricLangRow(entry, index, curCode, onClick) {
        const code = String((entry && entry.lng) || '').toLowerCase();
        const active = !!(code && code === String(curCode || '').toLowerCase());
        const row = OA(document.createElement('div'), {
            className: 'player-source-row' + (active ? ' active' : '')
        });
        const num = OA(document.createElement('div'), { className: 'ps-num' });
        num.innerHTML = active ? svg_lrc : String(index + 1);
        const codeEl = OA(document.createElement('div'), {
            className: 'ps-code',
            innerHTML: langLabel(code, 'short')
        });
        const meta = OA(document.createElement('div'), { className: 'ps-meta' });
        meta.append(OA(document.createElement('span'), {
            className: 'ps-native',
            innerHTML: langLabel(code, 'native')
        }));
        row.append(num, codeEl, meta);
        if (typeof onClick === 'function') {
            row.addEventListener('click', () => onClick(code, entry, index));
        }
        return row;
    }

    function renderPlayerLyricsPanel(body) {
        const P = ensurePlayer();
        const item = P.nowPlaying && P.nowPlaying.item;
        const list = getItemLyricEntries(item).slice().sort((a, b) =>
            String(a.lng || '').toLowerCase().localeCompare(String(b.lng || '').toLowerCase())
        );
        const wrap = OA(document.createElement('div'), { className: 'player-source-list' });
        if (!list.length) {
            wrap.append(OA(document.createElement('div'), {
                className: 'text2',
                innerHTML: 'No lyrics for this track'
            }));
            body.append(wrap);
            return;
        }
        let cur = '';
        try { cur = String(GetSetting('lyricLang') || LyricsEngine.lang || '').toLowerCase(); } catch (e) {}
        list.forEach((entry, i) => {
            wrap.append(buildLyricLangRow(entry, i, cur, (code) => {
                selectLyricLang(code);
                openPlayerPanel('lyrics');
            }));
        });
        body.append(wrap);
    }

    function makeToggleRow(label, key, onChange) {
        const row = OA(document.createElement('div'), { className: 'player-toggle-row' });
        row.append(OA(document.createElement('div'), { className: 'label', innerHTML: label }));
        const on = !!GetSetting(key);
        const tog = OA(document.createElement('div'), {
            className: 'player-toggle' + (on ? ' on' : ''),
            innerHTML: '<span></span>'
        });
        tog.addEventListener('click', () => {
            const next = !tog.classList.contains('on');
            tog.classList.toggle('on', next);
            SetSetting(key, next);
            if (typeof onChange === 'function') onChange(next);
        });
        row.append(tog);
        return row;
    }

    function renderPlayerSettingsPanel(body) {
        // ---- UI ----
        const secUi = OA(document.createElement('div'), { className: 'player-panel-section' });
        secUi.append(OA(document.createElement('div'), { className: 'sec-title', innerHTML: 'Interface' }));
        secUi.append(makeToggleRow('Spinning header', 'rotatingHeader', (on) => {
            applyMediaStageSpin(on);
        }));
        secUi.append(makeToggleRow('Keep controls visible', 'keepControllerVisible', (on) => {
            if (on) {
                const box = document.getElementById('player-box');
                if (box) box.classList.remove('controls-hidden');
            } else {
                armPlayerControlsHide();
            }
        }));
        body.append(secUi);

        // ---- Quality (from actual playable sources) ----
        const secQ = OA(document.createElement('div'), { className: 'player-panel-section' });
        secQ.append(OA(document.createElement('div'), { className: 'sec-title', innerHTML: 'Quality' }));
        const qList = OA(document.createElement('div'), { className: 'player-quality-list' });
        const P = ensurePlayer();
        const item = P.nowPlaying && P.nowPlaying.item;
        const isVideo = !!(P.nowPlaying && P.nowPlaying.player === 'video');
        const sources = getPlayableSources(item);
        // unique bits desc
        const bits = [];
        const seen = new Set();
        sources.forEach((s) => {
            const b = sourceBit(s);
            if (!seen.has(b)) { seen.add(b); bits.push(b); }
        });
        bits.sort((a, b) => b - a);
        const prefKey = isVideo ? 'videoQuality' : 'audioQuality';
        // map pref high/medium/low to nearest available
        const currentIdx = P.nowPlaying ? (P.nowPlaying.sourceIndex || 0) : 0;
        const currentBit = sources[currentIdx] ? sourceBit(sources[currentIdx]) : null;
        if (!bits.length) {
            qList.append(OA(document.createElement('div'), {
                className: 'text2',
                innerHTML: 'No playable sources'
            }));
        } else {
            bits.forEach((bit) => {
                const row = OA(document.createElement('div'), {
                    className: 'player-quality-item' + (currentBit === bit ? ' active' : '')
                });
                row.append(OA(document.createElement('span'), {
                    className: bitBadgeClass(bit, isVideo),
                    innerHTML: formatBitLabel(bit, isVideo)
                }));
                row.addEventListener('click', () => {
                    // pick first playable source with this bit
                    const idx = sources.findIndex((s) => sourceBit(s) === bit);
                    if (idx < 0) return;
                    // store soft preference
                    if (bits.length) {
                        const maxB = bits[0];
                        const minB = bits[bits.length - 1];
                        let pref = 'medium';
                        if (bit === maxB) pref = 'high';
                        else if (bit === minB) pref = 'low';
                        SetSetting(prefKey, pref);
                    }
                    PlayMediaSourceAt(idx, { preserveTime: true });
                    openPlayerPanel('settings'); // refresh active
                });
                qList.append(row);
            });
        }
        secQ.append(qList);
        body.append(secQ);

        // ---- نمایش لیریک روی خود پلیر (فقط stage) ----
        const secLyrOn = OA(document.createElement('div'), { className: 'player-panel-section' });
        secLyrOn.append(OA(document.createElement('div'), { className: 'sec-title', innerHTML: 'Lyrics on player' }));
        secLyrOn.append(makeToggleRow('Show lyrics', 'playerShowLyrics', () => {
            applyPlayerLyricsVisibility();
        }));
        body.append(secLyrOn);

        // ---- Lyric font size (پیوسته) + presets + family ----
        const secL = OA(document.createElement('div'), { className: 'player-panel-section' });
        secL.append(OA(document.createElement('div'), { className: 'sec-title', innerHTML: 'Lyrics size' }));
        const fsWrap = OA(document.createElement('div'), { className: 'lyric-size-slider', style: 'max-width:100%' });
        const curPx = getLyricFontPx();
        const range = OA(document.createElement('input'), {
            type: 'range',
            id: 'player-lyric-size',
            min: String(LYRIC_SIZE_MIN),
            max: String(LYRIC_SIZE_MAX),
            step: '1',
            value: String(curPx)
        });
        range.addEventListener('input', () => setLyricFontPx(range.value));
        fsWrap.append(
            OA(document.createElement('span'), { className: 'lz-lab', innerHTML: 'S' }),
            range,
            OA(document.createElement('span'), { className: 'lz-lab', innerHTML: 'XL' })
        );
        secL.append(fsWrap);
        // S M L XL — کلیک = پرش دقیق اسلایدر به همان سایز
        const presetWrap = OA(document.createElement('div'), {
            className: 'player-font-size lyric-size-presets',
            style: 'margin-top:10px'
        });
        const activePreset = lyricPresetForPx(curPx);
        [
            { v: 'sm', l: 'S' },
            { v: 'md', l: 'M' },
            { v: 'lg', l: 'L' },
            { v: 'xl', l: 'XL' }
        ].forEach((opt) => {
            const b = OA(document.createElement('div'), {
                className: 'fs-btn' + (activePreset === opt.v ? ' active' : ''),
                innerHTML: opt.l
            });
            b.setAttribute('data-size', opt.v);
            b.addEventListener('click', () => {
                const px = LYRIC_SIZE_PRESETS[opt.v] || 16;
                setLyricFontPx(px, opt.v);
            });
            presetWrap.append(b);
        });
        secL.append(presetWrap);
        const ffWrap = OA(document.createElement('div'), { className: 'lyric-font-keys', style: 'margin-top:10px' });
        const curFf = GetSetting('lyricFontFamily') || '';
        ['f1', 'f2', 'f3', 'f4'].forEach((k) => {
            const b = OA(document.createElement('div'), {
                className: 'fs-btn' + (curFf === k ? ' active' : ''),
                innerHTML: k.toUpperCase()
            });
            b.setAttribute('data-font', k);
            b.addEventListener('click', () => {
                let next = k;
                if ((GetSetting('lyricFontFamily') || '') === k) next = '';
                SetSetting('lyricFontFamily', next);
                applyLyricFontFamily(next);
            });
            ffWrap.append(b);
        });
        secL.append(ffWrap);
        body.append(secL);
        
        if (!isVideo) {
            // ---- Lyrics display mode ----
            const secLM = OA(document.createElement('div'), { className: 'player-panel-section' });
            secLM.append(OA(document.createElement('div'), { className: 'sec-title', innerHTML: 'Lyrics style' }));
            const lmWrap = OA(document.createElement('div'), { className: 'player-font-size' });
            const curLm = GetSetting('lyricDisplayMode') || 'normal';
            [
                { v: 'normal', l: 'Normal' },
                { v: 'line', l: 'Line' },
                { v: 'focus', l: 'Focus' },
                { v: 'card', l: 'Card' }
            ].forEach((opt) => {
                const b = OA(document.createElement('div'), {
                    className: 'fs-btn' + (curLm === opt.v ? ' active' : ''),
                    innerHTML: opt.l
                });
                b.addEventListener('click', () => {
                    SetSetting('lyricDisplayMode', opt.v);
                    try { LyricsEngine.setDisplayMode(opt.v); } catch (e) {}
                    openPlayerPanel('settings');
                });
                lmWrap.append(b);
            });
            secLM.append(lmWrap);
            body.append(secLM);
        }

        // ---- More (placeholder) ----
        const secM = OA(document.createElement('div'), { className: 'player-panel-section' });
        secM.append(OA(document.createElement('div'), { className: 'sec-title', innerHTML: 'More' }));
        secM.append(makeToggleRow('Crossfade (soon)', 'crossfade', null));
        const sleepRow = OA(document.createElement('div'), { className: 'player-toggle-row' });
        sleepRow.append(OA(document.createElement('div'), { className: 'label', innerHTML: 'Sleep timer' }));
        const sleepVal = Number(GetSetting('sleepTimer') || 0);
        const sleepLabel = OA(document.createElement('div'), {
            className: 'text2',
            innerHTML: sleepVal ? (sleepVal + ' min') : 'Off'
        });
        sleepRow.addEventListener('click', () => {
            const opts = [0, 15, 30, 45, 60];
            const i = opts.indexOf(sleepVal);
            const next = opts[(i + 1) % opts.length];
            SetSetting('sleepTimer', next);
            sleepLabel.innerHTML = next ? (next + ' min') : 'Off';
            // actual timer wiring later
        });
        sleepRow.append(sleepLabel);
        secM.append(sleepRow);
        body.append(secM);
    }

    function renderPlayerSourcesPanel(body) {
        const P = ensurePlayer();
        const item = P.nowPlaying && P.nowPlaying.item;
        const isVideo = P.nowPlaying && P.nowPlaying.player === 'video';
        // همه سورس‌های قابل پخش (بدون demo)
        const sources = getPlayableSources(item);
        const list = OA(document.createElement('div'), { className: 'player-source-list' });
        if (!sources.length) {
            list.append(OA(document.createElement('div'), {
                className: 'text2',
                innerHTML: 'No sources'
            }));
            body.append(list);
            return;
        }
        const curIdx = P.nowPlaying ? (P.nowPlaying.sourceIndex || 0) : -1;
        sources.forEach((src, i) => {
            const row = OA(document.createElement('div'), {
                className: 'player-source-row' + (i === curIdx ? ' active' : '')
            });
            // شماره یا eq
            const num = OA(document.createElement('div'), { className: 'ps-num' });
            if (i === curIdx) {
                num.innerHTML = svg_eql;
            } else {
                num.innerHTML = String(i + 1);
            }
            row.append(num);

            // تامب owner
            const oid = sourceOwnerId(src);
            let owner = (src.owner && typeof src.owner === 'object') ? src.owner : null;
            if (!owner || !owner.name) owner = getOwner(oid) || owner;
            const thumbBox = OA(document.createElement('div'), { className: 'ps-thumb' });
            const thumbUrl = ownerThumbUrl(ownerMetaThumbKey(owner));
            if (thumbUrl) {
                thumbBox.append(OA(document.createElement('img'), {
                    src: thumbUrl,
                    alt: ''
                }));
            } else {
                thumbBox.append(OA(document.createElement('span'), {
                    className: 'placeholder rounded-circle',
                    innerHTML: svg_dons
                }));
            }
            row.append(thumbBox);

            let labelName = '';
            if (oid !== 0 && owner && owner.name) labelName = String(owner.name).trim();
            if (!labelName) labelName = hostLabelFromUrl(src.url) || ('Source ' + (i + 1));
            const meta = OA(document.createElement('div'), {
                className: 'ps-meta',
                innerHTML: labelName
            });
            row.append(meta);

            const bit = sourceBit(src);
            row.append(OA(document.createElement('span'), {
                className: bitBadgeClass(bit, isVideo),
                innerHTML: formatBitLabel(bit, isVideo)
            }));

            row.addEventListener('click', () => {
                if (i === curIdx) return;
                PlayMediaSourceAt(i, { preserveTime: true });
                openPlayerPanel('sources');
            });
            list.append(row);
        });
        body.append(list);
    }

    function applyMediaStageSpin(on) {
        const thumbWrap = document.querySelector('#media-stage .thumbail');
        if (!thumbWrap) return;
        if (on) {
            thumbWrap.classList.add('player-art-spin');
            try {
                const P = ensurePlayer();
                const playing = !!(P.nowPlaying && P.nowPlaying.isPlaying && !P.waiting);
                thumbWrap.classList.toggle('is-playing', playing);
            } catch (e) {
                thumbWrap.classList.remove('is-playing');
            }
        } else {
            thumbWrap.classList.remove('player-art-spin', 'is-playing');
        }
    }

    const LYRIC_SIZE_MIN = 12;
    const LYRIC_SIZE_MAX = 32;
    const LYRIC_SIZE_PRESETS = { sm: 13, md: 16, lg: 20, xl: 24 };
    const LYRIC_FONT_MAP = {
        f1: '"Vazirmatn", "Tahoma", "Segoe UI", sans-serif',
        f2: 'Georgia, "Times New Roman", serif',
        f3: '"Segoe UI", Roboto, "Helvetica Neue", sans-serif',
        f4: '"Courier New", Consolas, monospace'
    };

    function clampLyricPx(n) {
        n = Math.round(Number(n));
        if (!Number.isFinite(n)) n = 16;
        return Math.max(LYRIC_SIZE_MIN, Math.min(LYRIC_SIZE_MAX, n));
    }

    function getLyricFontPx() {
        const raw = GetSetting('lyricFontSizePx');
        if (raw != null && raw !== '' && Number.isFinite(Number(raw))) {
            return clampLyricPx(raw);
        }
        // مهاجرت از sm/md/lg/xl
        const key = GetSetting('lyricFontSize') || 'md';
        return clampLyricPx(LYRIC_SIZE_PRESETS[key] || 16);
    }

    /** نزدیک‌ترین رنج دکمه‌ای برای هایلایت فعال */
    function lyricPresetForPx(px) {
        px = clampLyricPx(px);
        const mids = [
            (LYRIC_SIZE_PRESETS.sm + LYRIC_SIZE_PRESETS.md) / 2,
            (LYRIC_SIZE_PRESETS.md + LYRIC_SIZE_PRESETS.lg) / 2,
            (LYRIC_SIZE_PRESETS.lg + LYRIC_SIZE_PRESETS.xl) / 2
        ];
        if (px < mids[0]) return 'sm';
        if (px < mids[1]) return 'md';
        if (px < mids[2]) return 'lg';
        return 'xl';
    }

    function syncLyricSizeControls(px) {
        px = clampLyricPx(px);
        const preset = lyricPresetForPx(px);
        document.querySelectorAll('#max-lyrics-size, #player-lyric-size').forEach((el) => {
            el.value = String(px);
        });
        document.querySelectorAll('.lyric-size-presets .fs-btn').forEach((b) => {
            const k = b.getAttribute('data-size') || '';
            b.classList.toggle('active', k === preset);
        });
    }

    function applyLyricFontSize(pxOrKey) {
        let px;
        if (typeof pxOrKey === 'string' && LYRIC_SIZE_PRESETS[pxOrKey] != null) {
            px = LYRIC_SIZE_PRESETS[pxOrKey];
        } else if (pxOrKey == null || pxOrKey === '') {
            px = getLyricFontPx();
        } else {
            px = clampLyricPx(pxOrKey);
        }
        const css = px + 'px';
        // فقط متغیر سراسری — باکس با --ha-lyric-box-size سایز خودش را نگه می‌دارد
        document.documentElement.style.setProperty('--ha-lyric-size', css);
        document.querySelectorAll('.ha-lyric-skin, [data-ha-lyric-skin]').forEach((el) => {
            // اگر باکس سایز اختصاصی دارد، inline ننویس
            if (el.style.getPropertyValue('--ha-lyric-box-size') || el.classList.contains('mini-lyric')) {
                el.style.fontSize = '';
                return;
            }
            el.style.fontSize = '';
        });
        syncLyricSizeControls(px);
    }

    function setLyricFontPx(px, fromPresetKey) {
        px = clampLyricPx(px);
        SetSetting('lyricFontSizePx', px);
        SetSetting('lyricFontSize', fromPresetKey || lyricPresetForPx(px));
        applyLyricFontSize(px);
    }

    function applyLyricFontFamily(key) {
        key = key === undefined ? (GetSetting('lyricFontFamily') || '') : key;
        const stack = LYRIC_FONT_MAP[key] || '';
        if (stack) {
            document.documentElement.style.setProperty('--ha-lyric-font', stack);
        } else {
            document.documentElement.style.removeProperty('--ha-lyric-font');
        }
        document.querySelectorAll('.ha-lyric-skin, [data-ha-lyric-skin]').forEach((el) => {
            if (stack) el.style.fontFamily = stack;
            else el.style.fontFamily = '';
        });
        document.querySelectorAll('.lyric-font-keys .fs-btn').forEach((b) => {
            const k = b.getAttribute('data-font') || '';
            b.classList.toggle('active', !!key && k === key);
        });
    }

    function applyLyricSkin() {
        applyLyricFontSize(getLyricFontPx());
        applyLyricFontFamily(GetSetting('lyricFontFamily') || '');
    }

    function wireMaxLyricsTools() {
        const slider = document.getElementById('max-lyrics-size');
        if (slider && !slider._haWired) {
            slider._haWired = true;
            slider.min = String(LYRIC_SIZE_MIN);
            slider.max = String(LYRIC_SIZE_MAX);
            slider.step = '1';
            slider.value = String(getLyricFontPx());
            const onSize = () => setLyricFontPx(slider.value);
            slider.addEventListener('input', onSize);
            slider.addEventListener('change', onSize);
        }
        const keys = document.getElementById('max-lyrics-fonts');
        if (keys && !keys._haWired) {
            keys._haWired = true;
            keys.addEventListener('click', (ev) => {
                const btn = ev.target && ev.target.closest ? ev.target.closest('.fs-btn') : null;
                if (!btn || !keys.contains(btn)) return;
                let key = btn.getAttribute('data-font') || '';
                const cur = GetSetting('lyricFontFamily') || '';
                if (cur === key) key = '';
                SetSetting('lyricFontFamily', key);
                applyLyricFontFamily(key);
            });
        }
        applyLyricSkin();
    }

    /**
     * player-box controls visible → hide #player-owner
     * controls-hidden (auto-hide) + shell open → show #player-owner
     * same idea as index syncPlayerOwnerVisibility
     */
    function syncPlayerOwnerVisibility() {
        try {
            const owner = document.getElementById('player-owner');
            const box = document.getElementById('player-box');
            if (!owner) return;

            const shellOpen = !!(Player && !Player.classList.contains('vis-none'));
            const boxGone = !box || box.classList.contains('vis-none');

            if (!shellOpen || boxGone) {
                owner.classList.add('vis-none');
                return;
            }

            /* controls showing → owner hidden; controls auto-hidden → owner shown */
            if (box.classList.contains('controls-hidden')) {
                owner.classList.remove('vis-none');
            } else {
                owner.classList.add('vis-none');
            }
        } catch (e) {}
    }

    function armPlayerControlsHide() {
        const P = ensurePlayer();
        if (P._controlsHideTimer) {
            clearTimeout(P._controlsHideTimer);
            P._controlsHideTimer = null;
        }
        const box = document.getElementById('player-box');
        if (!box || box.classList.contains('vis-none')) {
            syncPlayerOwnerVisibility();
            return;
        }
        if (GetSetting('keepControllerVisible')) {
            box.classList.remove('controls-hidden');
            syncPlayerOwnerVisibility();
            return;
        }
        // اگر پنل باز است محو نکن
        if (P._playerPanelMode) {
            syncPlayerOwnerVisibility();
            return;
        }
        P._controlsHideTimer = setTimeout(() => {
            if (GetSetting('keepControllerVisible')) return;
            if (P._playerPanelMode) return;
            box.classList.add('controls-hidden');
            syncPlayerOwnerVisibility();
        }, 4000);
        syncPlayerOwnerVisibility();
    }

    function revealPlayerControls() {
        const box = document.getElementById('player-box');
        if (box) box.classList.remove('controls-hidden');
        syncPlayerOwnerVisibility();
        armPlayerControlsHide();
    }


    function CRSC(ar, T, ART, options) {
        options = options || {};
        const aspectRatio = options.aspectRatio || ((T === 'musicvideo' || T === 'video') ? '16:9' : '1:1');
    
        const sec = OA(document.createElement("section"), {className: "section-carousel-container m-top-1"});
        const isVideoish = aspectRatio === '16:9';
        const sec_div = OA(document.createElement("div"), {className: "carousel-container " + (isVideoish ? "video" : "")});
        ar.forEach((entry) => {
            const cardType = T === 'mixed' && entry && typeof entry === 'object'
                ? entry.type : T;
            const id = entry && typeof entry === 'object' && entry.id != null
                ? entry.id : entry;
            
            let e = null;
            let url = HS;
            let TPS = svg_sng;
            
            if (cardType == 'song') {e = SN.song ? SN.song[id] : null; url = HS; }
            if (cardType == 'album') {e = SN.album ? SN.album[id] : null; url = HL; }
            if (cardType == 'video') {e = SN.video ? SN.video[id] : null; url = HV; }
            if (cardType == 'artist') {e = SN.artist ? SN.artist[id] : null; url = HA; }
            if (cardType == 'podcast') {e = SN.podcast ? SN.podcast[id] : null; url = HS; }
            if (cardType == 'playlist') {e = SN.playlist ? SN.playlist[id] : null; url = HPL; TPS = svg_pls; }
            if (cardType == 'musicvideo') {e = SN.musicvideo ? SN.musicvideo[id] : null; url = HV; }
			if (cardType == 'live') {e = SN.live ? SN.live[id] : null; url = HLV; TPS = typeof svg_liv !== 'undefined' ? svg_liv : svg_sng; }

            if (!e) {console.log("CRSC: " + cardType + " not found:", id);return;}

            let  artistList = [];
            let  primaryArtistUrl = "";
    
            if (ART && SN.artist && SN.artist[ART]) {
                artistList.push(SN.artist[ART]);
                primaryArtistUrl = SN.artist[ART].url || "";
            } else {
                
                const artistRefs = (e.artists && Array.isArray(e.artists)) ? e.artists : [];
                artistRefs.forEach((artistRef) => {

                    const artistId =
                        typeof artistRef === "object"
                            ? artistRef.id
                            : artistRef;
        
                    if (SN.artist && SN.artist[artistId]) {
                        artistList.push(SN.artist[artistId]);
                    }
                });
        
                if (artistList.length > 0) {
                    primaryArtistUrl = artistList[0].url || "";
                }
            }
    
            const el = OA(document.createElement("div"), {className: (cardType === "artist" ? "artist-box" : "item-box")});
            const elb = OA(document.createElement("div"), {className: "box"});
            elb._item = e;
            elb._type = cardType;
            elb.addEventListener("mouseenter", function () {
                    UHERO(this._item, this._type);
            });

            const itemSlug = e.url || String(e.id);
            const itemHref = cardType === 'live'
                ? liveRoute(e)
                : ((cardType === 'playlist' || cardType === 'artist')
                    ? (url + e.id + '/' + itemSlug)
                    : (url + e.id + '/' + (primaryArtistUrl ? primaryArtistUrl + '-' : '') + itemSlug));
            const ela = OA(document.createElement("a"), {href: itemHref});
            SetCardAutoPlayTarget(ela, e.id, cardType, e, ar);
            const art = OA(document.createElement("div"), {className: "artwork ratio " + (isVideoish ? "ratio-16x9" : "ratio-1x1")});
            const sep = OA(document.createElement("span"), {className: "placeholder " + (cardType === "artist" ? "rounded-circle" : ""), innerHTML: TPS });
            art.append(sep);
            
            const liveThumb = cardType === 'live' && e.meta
                ? (liveMediaType(e) === 'video' ? (e.meta.tmv || e.meta.tmb) : e.meta.tmb)
                : null;
            const srcThumb = liveThumb ? UT + liveThumb + '.jpg' : resolveThumbUrl(e, ART);
            if (srcThumb) art.append(OA(document.createElement('img'), { src: srcThumb }));

            ela.append(art);
            elb.append(ela);
            
            if(cardType !== "artist"){
                const mor = OA(document.createElement("div"), {className: "menu",innerHTML: svg_dot});
                mor.addEventListener("click", ()=>{CRBW(e.id,cardType);},false);
                
                const elp = OA(document.createElement("div"), {className: "play",innerHTML: svg_ply});
                elp._itemId = e.id;
                elp._itemType = cardType;
                elp.addEventListener('click', (ev) => {
                    ev.preventDefault();
                    ev.stopPropagation();
                    if (!e) return;
            
                    if (cardType === 'song' || cardType === 'podcast' || cardType === 'musicvideo' || cardType === 'video') {
                        setPlayQueue(ar, e.id, cardType);
                    } else if (cardType === 'live') {
                        setPlayQueue(ar, e.id, 'live');
                    } else if (cardType === 'album' || cardType === 'playlist') {
                        playCollectionFromCard(e.id, cardType);
                    }
                });
                elb.append(mor, elp);
            }
    
            const dt1 = OA(document.createElement("div"), {className: "text1"});
    
            const dta = OA(document.createElement("a"), {href: itemHref, innerHTML: e.name});
            SetCardAutoPlayTarget(dta, e.id, cardType, e, ar);
    
            dt1.append(dta);
    
            const dt2 = OA(document.createElement("div"), {className: "text2 artists-inline"});
            
            
            artistList.forEach((artistObj, j) => {
                const artL = OA(document.createElement("a"), {href: HA + artistObj.id + "/" + artistObj.url});
                const artN = OA(document.createElement("span"), {innerHTML: artistObj.name});
                artL.append(artN);
                artL.addEventListener("mouseenter", function () {
                        UHERO(artistObj, 'artist');
                });
                dt2.append(artL);
            
                if (j < artistList.length - 1) {
                    const sepSpan = OA(document.createElement("span"), {innerHTML: " - "});
                    dt2.append(sepSpan);
                }
            });
            
            el.append(elb, dt1, dt2);
            sec_div.append(el);
        });
    
        sec.append(sec_div);
    
        if (ar.length > 2) {
            CCRL(sec);
        }
    
        MCNT.append(sec);
        try { UpdateAllPlayButtons(); } catch (e) {}
    }

    function CRGC(ar,T,ART){
        if (!ar || !ar.length) return null;

        const sec = OA(document.createElement("section"), {className: "section-container m-top-1"});
        const isVideoish = (T === "musicvideo" || T === "video");
        const sec_div  = OA(document.createElement("div"), {className: "grid-container " + (isVideoish ? "musicvideo-grid-container" : "")});

        ar.forEach((id) => {
            // id ممکن است object باشد (مثلاً از e.artists)
            if (id && typeof id === 'object' && id.id != null) id = id.id;
            
            let e = null;
            let url = HS;
            let TPS = svg_sng;
            
            if (T == 'song') {e = SN.song ? SN.song[id] : null; url = HS; }
            if (T == 'album') {e = SN.album ? SN.album[id] : null; url = HL; }
            if (T == 'artist') {e = SN.artist ? SN.artist[id] : null; url = HA; }
            if (T == 'playlist') {e = SN.playlist ? SN.playlist[id] : null; url = HPL; TPS = svg_pls;}
            if (T == 'musicvideo') {e = SN.musicvideo ? SN.musicvideo[id] : null; url = HV; }
            if (T == 'video') {e = SN.video ? SN.video[id] : null; url = HV; }
            if (T == 'podcast') {e = SN.podcast ? SN.podcast[id] : null; url = HS; }
            
            if (!e) {
                console.log('CRGC: ' + T + ' not found:', id);
                return; // داخل forEach = continue
            }

            let  artistList = [];
            let  primaryArtistUrl = "";
    
            if (ART && SN.artist && SN.artist[ART]) {
                artistList.push(SN.artist[ART]);
                primaryArtistUrl = SN.artist[ART].url || "";
            } else {
                
                const artistRefs = (e.artists && Array.isArray(e.artists)) ? e.artists : [];
                artistRefs.forEach((artistRef) => {

                    const artistId =
                        typeof artistRef === "object"
                            ? artistRef.id
                            : artistRef;
        
                    if (SN.artist && SN.artist[artistId]) {
                        artistList.push(SN.artist[artistId]);
                    }
                });
        
                if (artistList.length > 0) {
                    primaryArtistUrl = artistList[0].url || "";
                }
            }
            
            const el = OA(document.createElement("div"), {className: (T === "artist" ? "artist-box" : "item-box")});
            const elb = OA(document.createElement("div"), {className: "box"});
            elb._item = e;
            elb._type = T;
            elb.addEventListener("mouseenter", function () {
                    UHERO(e, T);
            });

            const itemSlug = e.url || String(e.id);
            const itemHref = (T === 'playlist' || T === 'artist')
                ? (url + e.id + '/' + itemSlug)
                : (url + e.id + '/' + (primaryArtistUrl ? primaryArtistUrl + '-' : '') + itemSlug);
            const ela = OA(document.createElement("a"), {href: itemHref});
            SetCardAutoPlayTarget(ela, e.id, T, e, ar);
            const art = OA(document.createElement("div"), {
                    className: "artwork ratio " + (isVideoish ? "ratio-16x9" : "ratio-1x1")
                });
            const sep = OA(document.createElement("span"), {className: "placeholder " + (T === "artist" ? "rounded-circle" : ""), innerHTML: TPS});
            art.append(sep);

            const srcThumb = resolveThumbUrl(e, ART);
            if (srcThumb) art.append(OA(document.createElement('img'), { src: srcThumb }));
            
            ela.append(art);
            elb.append(ela);
            if(T !== "artist"){
                const mor = OA(document.createElement("div"), {className: "menu",innerHTML: svg_dot});
                mor._item = e;
                mor._type = T;
                mor.addEventListener("click", ()=>{CRBW(e.id,T);},false);
                
                const elp = OA(document.createElement("div"), {className: "play",innerHTML: svg_ply});
                elp._itemId = e.id;
                elp._itemType = T;
                elp.addEventListener('click', (ev) => {
                    ev.preventDefault();
                    ev.stopPropagation();
                    if (!e) return;
            
                    if (T === 'song' || T === 'podcast' || T === 'musicvideo' || T === 'video') {
                        setPlayQueue(ar, e.id, T);
                        return;
                    }
                    if (T === 'album' || T === 'playlist') {
                        playCollectionFromCard(e.id, T);
                    }
                });
    
                elb.append(mor, elp);
            }
            const dt1 = OA(document.createElement("div"), {className: "text1"});
            const dta = OA(document.createElement("a"), {href: itemHref, innerHTML: e.name});
            SetCardAutoPlayTarget(dta, e.id, T, e, ar);
    
            dt1.append(dta);
    
            const dt2 = OA(document.createElement("div"), {className: "text2 artists-inline"});
            
            
            artistList.forEach((artistObj, j) => {
                const artL = OA(document.createElement("a"), {href: HA + artistObj.id + "/" + artistObj.url});
                const artN = OA(document.createElement("span"), {innerHTML: artistObj.name});
                artL.append(artN);
                artL.addEventListener("mouseenter", function () {
                        UHERO(artistObj, 'artist');
                });
                dt2.append(artL);
            
                if (j < artistList.length - 1) {
                    const sepSpan = OA(document.createElement("span"), {innerHTML: " - "});
                    dt2.append(sepSpan);
                }
            });
            
            el.append(elb, dt1, dt2);
            sec_div.append(el);
        }); 

        sec.append(sec_div);
        try { UpdateAllPlayButtons(); } catch (e) {}
        return sec;
    }
    
    function CRAL(artists) {

        var art = OA(document.createElement("div"), {className: "artists-list m-top-1"});
        var list = (artists && Array.isArray(artists)) ? artists : [];
    
        for (var ai = 0; ai < list.length; ai++) {
    
            var artistId = (typeof list[ai] === 'object') ? list[ai].id : list[ai];
            var artist = SN.artist ? SN.artist[artistId] : null;
    
            if (!artist) {
                console.log("CRAL: Artist not found:", artistId);
                continue;
            }
    
            var artistDiv = OA(document.createElement("div"), {className: "list"});
            art.appendChild(artistDiv);
            
            var dtm = OA(document.createElement("div"), {className: "thumbail rounded-circle"});
            var artistThumb = artist.meta && artist.meta.tmb ? artist.meta.tmb : "undefined";
            var artistImg = OA(document.createElement("img"), {className: "rounded-circle", src: UT + artistThumb + ".jpg"});
            dtm.appendChild(artistImg);
            artistDiv.appendChild(dtm);
    
            var artistLink = OA(document.createElement("a"), {href: HA + artist.id + "/" + artist.url});
            var artistName = OA(document.createElement("span"), {innerHTML: artist.name});
            artistLink.appendChild(artistName);
            artistDiv.appendChild(artistLink);
        }
    
        return art;
    }

    function CRGL(ar,T,ART){

        const sec = OA(document.createElement("section"), {className: "track-line-container m-top-1"});
        if (!ar || !ar.length) return sec;
        
        ar.forEach((id) => {
            if (id && typeof id === 'object' && id.id != null) id = id.id;
            
            let e = null;
            let url = HS;
            let TPS = svg_sng;
            
            if (T == 'song') {e = SN.song ? SN.song[id] : null; url = HS; }
            if (T == 'podcast') {e = SN.podcast ? SN.podcast[id] : (SN.song ? SN.song[id] : null); url = HS; }
            if (T == 'album') {e = SN.album ? SN.album[id] : null; url = HL; }
            if (T == 'playlist') {e = SN.playlist ? SN.playlist[id] : null; url = HPL; TPS = svg_pls;}
            if (T == 'musicvideo') {e = SN.musicvideo ? SN.musicvideo[id] : null; url = HV; }
            if (T == 'video') {e = SN.video ? SN.video[id] : null; url = HV; }
            
            if (!e) {
                console.log('CRGL: ' + T + ' not found:', id);
                return;
            }

            let  artistList = [];
            let  primaryArtistUrl = "";
    
            if (ART && SN.artist && SN.artist[ART]) {
                artistList.push(SN.artist[ART]);
                primaryArtistUrl = SN.artist[ART].url || "";
            } else {
                const artistRefs = (e.artists && Array.isArray(e.artists)) ? e.artists : [];
                artistRefs.forEach((artistRef) => {
                    const artistId =
                        typeof artistRef === "object"
                            ? artistRef.id
                            : artistRef;
                    if (SN.artist && SN.artist[artistId]) {
                        artistList.push(SN.artist[artistId]);
                    }
                });
                if (artistList.length > 0) {
                    primaryArtistUrl = artistList[0].url || "";
                }
            }

            // لینک: پلی‌لیست بدون پیشوند آرتیست
            const itemSlug = (e.url || String(e.id || id));
            const href = (T === 'playlist')
                ? (url + e.id + '/' + itemSlug)
                : (url + e.id + '/' + (primaryArtistUrl ? primaryArtistUrl + '-' : '') + itemSlug);
            
            const el = OA(document.createElement("div"), {className: "track-line"});
            const elb = OA(document.createElement("div"), {className: "box"});
            elb._item = e;
            elb._type = T;
            elb.addEventListener("mouseenter", function () {
                    UHERO(this._item, this._type);
            });
            
            const ela = OA(document.createElement("a"), {href: href});
            SetCardAutoPlayTarget(ela, e.id, T, e, ar);
            const art = OA(document.createElement("div"), {className: "artwork ratio ratio-1x1"});
            const sep = OA(document.createElement("span"), {className: "placeholder", innerHTML: TPS});
            art.append(sep);
            
            const srcThumb = resolveThumbUrl(e, ART);
            if (srcThumb) art.append(OA(document.createElement('img'), { src: srcThumb }));

            ela.addEventListener("mouseenter", function () {UHERO(e, T);});
            ela.append(art);
            
            const dpl = OA(document.createElement("div"), {className: "play", innerHTML: svg_ply});
            dpl._itemId = e.id;
            dpl._itemType = T;
            dpl.addEventListener('click', (ev) => {
                ev.preventDefault();
                ev.stopPropagation();
                if (!e) return;
                if (T === 'song' || T === 'podcast' || T === 'musicvideo' || T === 'video') {
                    setPlayQueue(ar, e.id, T);
                } else if (T === 'album' || T === 'playlist') {
                    playCollectionFromCard(e.id, T);
                }
            });
            const dst = OA(document.createElement("div"), {className: "texts"});
            const det = OA(document.createElement("div"), {className: "title"}); 
            const tta = OA(document.createElement("a"), {draggable: "false", href: href, innerHTML: e.name || 'Playlist'});
            SetCardAutoPlayTarget(tta, e.id, T, e, ar);
            tta.addEventListener("mouseenter", function () {UHERO(e, T);});
            det.append(tta);      

            const dt2 = OA(document.createElement("div"), {className: "text2 artist artists-inline"});
            if (T === 'playlist') {
                // زیر آرتیست: تعداد آیتم / مالک
                let sub = '';
                const n = (e.meta && (e.meta.nci || e.meta.ncs)) || (Array.isArray(e.items) ? e.items.length : 0);
                if (n) sub = n + (n === 1 ? ' item' : ' items');
                if (e.owner_name) sub = (sub ? sub + ' · ' : '') + e.owner_name;
                if (sub) {
                    dt2.append(OA(document.createElement('span'), { innerHTML: sub }));
                }
            } else {
                artistList.forEach((artistObj, j) => {
                    const artL = OA(document.createElement("a"), {href: HA + artistObj.id + "/" + artistObj.url});
                    const artN = OA(document.createElement("span"), {innerHTML: artistObj.name});
                    artL.append(artN);
                    artL._item = artistObj.id;
                    artL._type = 'artist';
                    artL.addEventListener("mouseenter", function () {UHERO(artistObj, 'artist');});
                    dt2.append(artL);
                    if (j < artistList.length - 1) {
                        dt2.append(OA(document.createElement("span"), {innerHTML: " - "}));
                    }
                });
            }
            
            const dmt = OA(document.createElement('div'), { className: 'meta' });
            dmt.append(
                OA(document.createElement('div'), {
                    className: 'date',
                    innerHTML: e.meta?.bd || e.meta?.rls || ''
                }),
                OA(document.createElement('div'), {
                    className: 'duration',
                    innerHTML: itemDurationText(e) || ''
                })
            );
            const dma = OA(document.createElement('div'), { className: 'more-arrow' });
            const mor = OA(document.createElement("div"), {className: "more", innerHTML: svg_dot});
            mor.addEventListener("click", ()=>{CRBW(e.id,T);},false);
            
            dst.append(det,dt2);
            el.append(ela,dpl,dst,dmt,dma,mor);
            sec.append(el);
        });

        MCNT.append(sec);
        try { UpdateAllPlayButtons(); } catch (e) {}
        return sec;
    }
    
    /**
     * تامب آیتم از SN (بدون شبکه)
     * ویدیو/موزیک‌ویدیو: اولویت meta.tmv سپس meta.tmb
     * @param {object} e     آیتم song/album/video/...
     * @param {string|number} [ART]  ایدی اجباری یک آرتیست (مثلاً صفحهٔ آرتیست)
     * @returns {string|null}  کلید تامب یا null
     */
    function resolveThumb(e, ART) {
        if (e && e.meta) {
            const isVideoish =
                e.meta.type === 'video' ||
                e.meta.type === 'musicvideo' ||
                e.type === 'video' ||
                e.type === 'musicvideo';
            // ویدیو: اول tmv (تامب ویدیویی)، بعد tmb
            if (isVideoish) {
                if (e.meta.tmv) return e.meta.tmv;
                if (e.meta.tmb) return e.meta.tmb;
            } else if (e.meta.tmb) {
                return e.meta.tmb;
            }
        }
    
        // آرتیست صریح
        if (ART != null && SN.artist && SN.artist[ART]) {
            const a = SN.artist[ART];
            if (a.meta && a.meta.tmb) return a.meta.tmb;
        }
    
        // لیست artists روی خود آیتم
        const refs = e && Array.isArray(e.artists) ? e.artists : [];
        for (let i = 0; i < refs.length; i++) {
            const aid = typeof refs[i] === 'object' ? refs[i].id : refs[i];
            if (aid == null || !SN.artist || !SN.artist[aid]) continue;
            const a = SN.artist[aid];
            if (a.meta && a.meta.tmb) return a.meta.tmb;
        }
    
        return null;
    }
    
    /** اختیاری: همان + URL کامل */
    function resolveThumbUrl(e, ART) {
        const t = resolveThumb(e, ART);
        return t ? UT + t + '.jpg' : '';
    }

    /**
     * تامب مخصوص artwork پلیر (چرخش مربعی):
     * اولویت: tmb → tmv → cvr → (fallback هنرمند مثل resolveThumb)
     */
    /**
     * پس‌زمینه media-stage: art → tmv → tmb
     */
    function resolveMediaStageBg(e) {
        if (e && e.meta) {
            if (e.meta.art) return e.meta.art;
            if (e.meta.tmv) return e.meta.tmv;
            if (e.meta.tmb) return e.meta.tmb;
        }
        const refs = e && Array.isArray(e.artists) ? e.artists : [];
        for (let i = 0; i < refs.length; i++) {
            const aid = typeof refs[i] === 'object' ? refs[i].id : refs[i];
            if (aid == null || !SN.artist || !SN.artist[aid]) continue;
            const a = SN.artist[aid];
            if (a.meta && a.meta.tmb) return a.meta.tmb;
        }
        return null;
    }

    function resolveMediaStageBgUrl(e) {
        const t = resolveMediaStageBg(e);
        return t ? UT + t + '.jpg' : '';
    }

    function resolvePlayerArtThumb(e) {
        if (e && e.meta) {
            if (e.meta.tmb) return e.meta.tmb;
            if (e.meta.tmv) return e.meta.tmv;
            if (e.meta.cvr) return e.meta.cvr;
        }
        // fallback: هنرمندهای آیتم
        const refs = e && Array.isArray(e.artists) ? e.artists : [];
        for (let i = 0; i < refs.length; i++) {
            const aid = typeof refs[i] === 'object' ? refs[i].id : refs[i];
            if (aid == null || !SN.artist || !SN.artist[aid]) continue;
            const a = SN.artist[aid];
            if (a.meta && a.meta.tmb) return a.meta.tmb;
        }
        return null;
    }

    function resolvePlayerArtThumbUrl(e) {
        const t = resolvePlayerArtThumb(e);
        return t ? UT + t + '.jpg' : '';
    }


    let svg_arrow_left = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12l14 0"></path><path d="M5 12l6 6"></path><path d="M5 12l6 -6"></path></svg>';
    let svg_arrow_right = '<svg style="width:20px;height:20px" version="1.1" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12l14 0"></path><path d="M13 18l6 -6"></path><path d="M13 6l6 6"></path></svg>';
    
    function CCRL(sec, options) {

    options = Object.assign({
        step: "item",
        behavior: "smooth",
        keyboard: true,
        wheel: false,
        touch: false
    }, options || {});


    const container = sec.querySelector(".carousel-container");

    if (!container) {
        return null;
    }


    /*
     * --------------------------------------------------
     * Controller DOM
     * --------------------------------------------------
     */
     
    let touchStartX = 0;
    let touchStartY = 0;
    let touchMoved = false;

    const back = OA(document.createElement("div"), {
        className: "carousel-controller back"
    });

    const backContainer = OA(document.createElement("div"), {
        className: "carousel-button-container"
    });

    const backButton = OA(document.createElement("div"), {
        className: "carousel-button"
    });

    const next = OA(document.createElement("div"), {
        className: "carousel-controller next"
    });

    const nextContainer = OA(document.createElement("div"), {
        className: "carousel-button-container"
    });

    const nextButton = OA(document.createElement("div"), {
        className: "carousel-button"
    });


    const backIcon = OA(document.createElement("span"), {
        innerHTML: svg_arrow_left
    });

    const nextIcon = OA(document.createElement("span"), {
        innerHTML: svg_arrow_right
    });


    backButton.append(backIcon);
    nextButton.append(nextIcon);

    backContainer.append(backButton);
    nextContainer.append(nextButton);

    back.append(backContainer);
    next.append(nextContainer);

    sec.append(back, next);


    /*
     * --------------------------------------------------
     * Controller
     * --------------------------------------------------
     */

    const controller = {

        section: sec,

        container: container,

        back: backButton,

        next: nextButton,

        options: options,

        moveAmount: 0,


        /*
         * ----------------------------------------------
         * Calculate movement amount
         * ----------------------------------------------
         */

        calculateMoveAmount() {

            const items = container.children;

            if (!items.length) {
                return container.clientWidth;
            }


            if (options.step === "page") {

                return container.clientWidth;
            }


            if (items.length < 2) {

                return container.clientWidth;
            }


            const first = items[0];

            const second = items[1];


            const firstRect =
                first.getBoundingClientRect();

            const secondRect =
                second.getBoundingClientRect();


            const amount =
                Math.abs(
                    secondRect.left -
                    firstRect.left
                );


            return amount > 0
                ? amount
                : container.clientWidth;
        },


        /*
         * ----------------------------------------------
         * Update button state
         * ----------------------------------------------
         */

        update() {

            const maxScroll = Math.max(
                0,
                container.scrollWidth -
                container.clientWidth
            );
        
            const currentScroll =
                container.scrollLeft;
        
            const atStart =
                currentScroll <= 1;
        
            const atEnd =
                currentScroll >= maxScroll - 1;
        
            backButton.classList.toggle(
                "is-hidden",
                atStart
            );
        
            nextButton.classList.toggle(
                "is-hidden",
                atEnd
            );
        },


        /*
         * ----------------------------------------------
         * Next
         * ----------------------------------------------
         */

        next() {
            this.moveAmount = this.calculateMoveAmount();
        
            const maxScroll = Math.max(
                0,
                container.scrollWidth - container.clientWidth
            );
        
            const target = Math.min(
                container.scrollLeft + this.moveAmount,
                maxScroll
            );
        
            container.scrollTo({
                left: target,
                behavior: options.behavior
            });
        },


        /*
         * ----------------------------------------------
         * Previous
         * ----------------------------------------------
         */

        previous() {
            this.moveAmount = this.calculateMoveAmount();
        
            const target = Math.max(
                container.scrollLeft - this.moveAmount,
                0
            );
        
            container.scrollTo({
                left: target,
                behavior: options.behavior
            });
        },


        /*
         * ----------------------------------------------
         * Refresh
         * ----------------------------------------------
         */

        refresh() {

            this.moveAmount =
                this.calculateMoveAmount();

            this.update();
        },


        /*
         * ----------------------------------------------
         * Destroy
         * ----------------------------------------------
         */

        destroy() {

            nextButton.removeEventListener(
                "click",
                onNext
            );


            backButton.removeEventListener(
                "click",
                onBack
            );


            container.removeEventListener(
                "scroll",
                onScroll
            );

            if (options.touch) {
            
                container.removeEventListener(
                    "touchstart",
                    onTouchStart
                );
            
                container.removeEventListener(
                    "touchmove",
                    onTouchMove
                );
            
                container.removeEventListener(
                    "touchend",
                    onTouchEnd
                );
            }
            
            resizeObserver.disconnect();


            sec._carousel = null;
        }
    };


    /*
     * --------------------------------------------------
     * Events
     * --------------------------------------------------
     */

    function onNext() {
        controller.next();
    }

    function onBack() {
        controller.previous();
    }

    function onScroll() {
        controller.update();
    }
    
    function onTouchStart(e) {

        if (!options.touch) {
            return;
        }
    
        if (!e.touches || !e.touches.length) {
            return;
        }
    
        touchStartX =
            e.touches[0].clientX;
    
        touchStartY =
            e.touches[0].clientY;
    
        touchMoved = false;
    }
    
    function onTouchMove(e) {

        if (!options.touch) {
            return;
        }
    
        if (!e.touches || !e.touches.length) {
            return;
        }
    
        const x =
            e.touches[0].clientX;
    
        const y =
            e.touches[0].clientY;
    
        const deltaX =
            x - touchStartX;
    
        const deltaY =
            y - touchStartY;
    
        if (
            Math.abs(deltaX) >
            Math.abs(deltaY)
        ) {
            touchMoved = true;
        }
    }

    function onTouchEnd(e) {
    
        if (!options.touch) {
            return;
        }
    
        if (!e.changedTouches || !e.changedTouches.length) {
            return;
        }
    
        if (!touchMoved) {
            return;
        }
    
        const touchEndX =
            e.changedTouches[0].clientX;
    
        const deltaX =
            touchEndX - touchStartX;
    
        const threshold = 40;
    
        if (Math.abs(deltaX) < threshold) {
            return;
        }
    
        if (deltaX < 0) {
            controller.next();
        } else {
            controller.previous();
        }
    
        touchMoved = false;
    }

    nextButton.addEventListener(
        "click",
        onNext
    );


    backButton.addEventListener(
        "click",
        onBack
    );


    container.addEventListener(
        "scroll",
        onScroll
    );
    
    if (options.touch) {

        container.addEventListener(
            "touchstart",
            onTouchStart,
            { passive: true }
        );
    
        container.addEventListener(
            "touchmove",
            onTouchMove,
            { passive: true }
        );
    
        container.addEventListener(
            "touchend",
            onTouchEnd,
            { passive: true }
        );
    }


    const resizeObserver = new ResizeObserver(() => {
        controller.refresh();
    });
    
    resizeObserver.observe(container);


    /*
     * --------------------------------------------------
     * Store controller on section
     * --------------------------------------------------
     */

    sec._carousel = controller;


    /*
     * --------------------------------------------------
     * Initial state
     * --------------------------------------------------
     */

    requestAnimationFrame(() => {
        controller.refresh();
    });


    return controller;
}
    
    var MENU = document.querySelector(".menu");
    var HERO = document.querySelector("#hero");
    
    function UHERO(e, t) {
        if (!e) return;

        // رفرنس‌ها ممکن است بعد از بازسازی سایدبار کهنه باشند
        if (!MENU || !MENU.isConnected) {
            MENU = document.querySelector('.sidebar-content nav.menu') || document.querySelector('nav.menu');
        }
        if (!HERO || !HERO.isConnected) {
            HERO = document.querySelector('#hero');
        }
        if (!MENU || !HERO) return;

        if (!MENU.classList.contains('row')) MENU.classList.add('row');
        HERO.innerHTML = '';

        t = String(t || (e.meta && e.meta.type) || e.type || 'song').toLowerCase();

        // شکل باکس + آیکون placeholder مثل بقیهٔ اپ
        let dtnClass = 'thumbail artwork ratio ratio-1x1';
        let TPS = typeof svg_sng !== 'undefined' ? svg_sng : '';
        if (t === 'artist') {
            dtnClass = 'thumbail artwork rounded-circle';
            TPS = typeof svg_usr !== 'undefined' ? svg_usr : TPS;
        } else if (t === 'musicvideo' || t === 'video') {
            dtnClass = 'thumbail artwork ratio ratio-16x9';
        } else if (t === 'playlist') {
            TPS = typeof svg_pls !== 'undefined' ? svg_pls : TPS;
        } else if (t === 'album') {
            TPS = typeof svg_pls !== 'undefined' ? svg_pls : TPS;
        }

        const dtn = OA(document.createElement('div'), { className: dtnClass });
        dtn.append(
            OA(document.createElement('span'), {
                className: 'placeholder' + (t === 'artist' ? ' rounded-circle' : ''),
                innerHTML: TPS
            })
        );

        const thumb = resolveThumb(e) || null;
        if (thumb) {
            dtn.append(
                OA(document.createElement('img'), {
                    className: t === 'artist' ? 'rounded-circle' : '',
                    src: UT + thumb + '.jpg',
                    alt: ''
                })
            );
        }

        const dct = OA(document.createElement('div'), { className: 'content' });
        dct.append(
            OA(document.createElement('div'), {
                className: 'title',
                innerHTML: e.name || e.name_fa || ''
            })
        );

        // پلی‌لیست: بدون CRAL — تعداد آیتم / مالک
        if (t === 'playlist') {
            let sub = '';
            const n =
                (e.meta && (e.meta.nci || e.meta.ncs || e.meta.ncp)) ||
                (Array.isArray(e.items) ? e.items.length : 0);
            if (n) sub = n + (Number(n) === 1 ? ' item' : ' items');
            if (e.owner_name) sub = (sub ? sub + ' · ' : '') + e.owner_name;
            if (sub) {
                dct.append(
                    OA(document.createElement('div'), {
                        className: 'text2',
                        innerHTML: sub
                    })
                );
            }
        } else if (e.artists && e.artists.length) {
            const art = CRAL(e.artists);
            if (art) dct.append(art);
        }

        HERO.append(dtn, dct);

        if (
            e.meta &&
            (e.meta.des ||
                e.meta.rls ||
                e.meta.bd ||
                e.meta.tlg ||
                e.meta.ins ||
                e.meta.ncp != null ||
                e.meta.dur != null)
        ) {
            HERO.append(CRAB(e.meta));
        }

        try {
            ADE();
        } catch (err) {}
    }

    function rebuildPlaylistPicker(dbs, itemId, itemType, RmvDBW) {
        dbs.innerHTML = '';
        LoadProfile();
        const ids = (SN.profile.playlist || []).filter(
            (pid) => SN.playlist && SN.playlist[pid]
        );
    
        if (!ids.length) {
            renderCreatePlaylistForm(dbs, itemId, itemType, RmvDBW);
            return;
        }
    
        dbs.append(
            OA(document.createElement('div'), {
                className: 'item text2',
                innerHTML: 'افزودن به پلی‌لیست'
            })
        );
    
        renderPlaylistPicker(dbs, itemId, itemType, () => RmvDBW());
    
        const addNew = OA(document.createElement('div'), {
            className: 'item focusable m-top-1',
            innerHTML: svg_a2p ? svg_a2p + 'افزودن پلی‌لیست جدید' : 'افزودن پلی‌لیست جدید'
        });
        addNew.addEventListener('click', () => {
            renderCreatePlaylistForm(dbs, itemId, itemType, RmvDBW);
        });
        dbs.append(addNew);
    }
    
    function renderCreatePlaylistForm(dbs, itemId, itemType, RmvDBW) {
        dbs.innerHTML = '';
    
        const limits = SN.playlistLimits || { playlists: 5 };
        const serverCount = countCloudPlaylists(); // پایین
        const willBeLocalOnly =
            SN.user?.loggedIn &&
            serverCount >= (limits.playlists || 5);
    
        dbs.append(
            OA(document.createElement('div'), {
                className: 'item text2',
                innerHTML: 'ساخت پلی‌لیست جدید'
            })
        );
    
        if (willBeLocalOnly) {
            dbs.append(
                OA(document.createElement('div'), {
                    className: 'item text2 sheet-warning',
                    innerHTML:
                        'ظرفیت پلی‌لیست حساب پر است. این لیست فقط روی این دستگاه ذخیره می‌شود و با حساب همگام نمی‌شود.'
                })
            );
        }
    
        const nameInput = OA(document.createElement('input'), {
            className: 'input focusable',
            type: 'text',
            maxlength: 100,
            placeholder: 'نام پلی‌لیست'
        });
        
        const Brow = OA(document.createElement('div'), {className: 'button-row m-top-1'});
    
        const createBtn = OA(document.createElement('div'), {className: 'btn btn-model-3', innerHTML: 'Create'});
        createBtn.addEventListener('click', async () => {
            const name = nameInput.value.trim();
            if (!name) return;
            createBtn.innerHTML = '...';
    
            let pl;
            if (willBeLocalOnly) {
                pl = createLocalPlaylist(name);
            } else {
                pl = await createPlaylist(name);
                // createPlaylist در صورت playlist_limit باید createLocalPlaylist برگرداند
            }
    
            if (!pl) {
                createBtn.innerHTML = 'خطا';
                return;
            }
    
            if (itemId != null && itemType) {
                addItemToPlaylist(pl.id, itemId, itemType);
                RmvDBW();
                return;
            }
    
            rebuildPlaylistPicker(dbs, itemId, itemType, RmvDBW);
        });
    
        LoadProfile();
        const hasAny = (SN.profile.playlist || []).some(
            (pid) => SN.playlist && SN.playlist[pid]
        );
        if (hasAny && itemId) {
            const back = OA(document.createElement('div'), {className: 'btn btn-model-3', innerHTML: 'Back to List'});
            back.addEventListener('click', () => {
                rebuildPlaylistPicker(dbs, itemId, itemType, RmvDBW);
            });
            Brow.append(back, createBtn);
            dbs.append(nameInput, Brow);
        } else if (hasAny) {
            const back = OA(document.createElement('div'), {className: 'btn btn-model-3', innerHTML: 'Cancel'});
            back.addEventListener('click', () => {
                RmvDBW();
            });
            Brow.append(back, createBtn);
            dbs.append(nameInput, Brow);
        }
    
        setTimeout(() => nameInput.focus(), 50);
    }
    
    function renderDeletePlaylistConfirm(dbs, playlistId, RmvDBW) {
        dbs.innerHTML = '';
    
        dbs.append(
            OA(document.createElement('div'), {
                className: 'item text2',
                innerHTML: 'آیا از حذف کامل مطمئن هستید؟ با حذف پلی‌لیست، آیتم‌های آن نیز حذف می‌شوند.'
            })
        );
    
        const yes = OA(document.createElement('div'), {
            className: 'item focusable',
            innerHTML: 'بله، حذف شود'
        });
        const no = OA(document.createElement('div'), {
            className: 'item focusable',
            innerHTML: 'خیر'
        });
    
        yes.addEventListener('click', async () => {
            yes.innerHTML = '...';
            await deletePlaylistCompletely(playlistId);
            RmvDBW();
            // اگر روی صفحهٔ همان پلی‌لیست بودیم → برو library یا home
            const path = location.pathname || '';
            if (path.includes('/playlist/' + playlistId) || path.includes('/playlist/')) {
                chp('/library/playlist'); // یا chp() هوم
            }
        });
    
        no.addEventListener('click', () => {
            // برگشت به منوی عادی پلی‌لیست
            RmvDBW();
            CRBW(playlistId, 'playlist');
            // یا rebuild منو بدون بستن sheet — اگر dbs را دستی پر می‌کنی
        });
    
        dbs.append(yes, no);
    }
    
    function renderPlaylistSheetMenu(dbs, e, id, RmvDBW) {
        dbs.innerHTML = '';
    
        const btnPlay = OA(document.createElement('div'), {
            className: 'item focusable',
            innerHTML: svg_cpl + 'Play'
        });
        btnPlay.addEventListener('click', () => {
            RmvDBW();
            // PlayPlaylist(e);
        });
    
        const nodes = [btnPlay];
    
        if (isPlaylistOwner(e) && !e.system) {
            const btnVis = OA(document.createElement('div'), {
                className: 'item focusable',
                innerHTML: svg_cpl + (e.public ? 'Public' : 'Private')
            });
            btnVis.addEventListener('click', () => {
                togglePlaylistPublic(e, id, btnVis);
            });
    
            const btnEdit = OA(document.createElement('div'), {
                className: 'item focusable',
                innerHTML: svg_cpl + 'Edit'
            });
            btnEdit.addEventListener('click', () => {
                renderPlaylistEditForm(dbs, e, id, RmvDBW);
            });
    
            nodes.push(btnVis, btnEdit);
        }
    
        const isFav = IsFavorite('playlist', id);
        const btnFav = OA(document.createElement('div'), {
            className: 'item focusable',
            innerHTML: (isFav ? svg_fav2_m : svg_fav_m) + (isFav ? 'Unfollow' : 'Follow')
        });
        btnFav.addEventListener('click', () => {
            const now = ToggleFavorite('playlist', id);
            btnFav.innerHTML = (now ? svg_fav2_m : svg_fav_m) + (now ? 'Unfollow' : 'Follow');
        });
    
        const btnGo = OA(document.createElement('div'), {
            className: 'item',
            innerHTML: svg_g2s + 'Go to Playlist'
        });
        btnGo.addEventListener('click', () => {
            RmvDBW();
            chp(HPL + e.id + '/' + (e.url || ''));
        });
    
        nodes.push(btnFav, btnGo);
    
        if (isPlaylistOwner(e)) {
            const btnDel = OA(document.createElement('div'), {
                className: 'item',
                innerHTML: svg_r2p + 'Remove Playlist'
            });
            btnDel.addEventListener('click', () => {
                renderDeletePlaylistConfirm(dbs, id, RmvDBW);
            });
            nodes.push(btnDel);
        }
    
        const btnShare = OA(document.createElement('div'), {
            className: 'item focusable',
            innerHTML: svg_shr + 'Share'
        });
        btnShare.addEventListener('click', () => {
            const link =
                (typeof location !== 'undefined' ? location.origin : '') +
                HPL + e.id + '/' + (e.url || '');
            copyText(link, 'Playlist link copied');
        });
    
        const btnReport = OA(document.createElement('div'), {
            className: 'item focusable',
            innerHTML: svg_inf + 'Report'
        });
        btnReport.addEventListener('click', () => RmvDBW());
    
        nodes.push(btnShare, btnReport);
        dbs.append(...nodes);
    }
    
    function renderPlaylistEditForm(dbs, e, id, RmvDBW) {
        dbs.innerHTML = '';
    
        const nameInput = OA(document.createElement('input'), {
            className: 'input focusable',
            type: 'text',
            maxlength: 100,
            value: e.name || '',
            placeholder: 'نام پلی‌لیست'
        });
    
        const desInput = OA(document.createElement('textarea'), {
            className: 'input focusable',
            maxlength: 500,
            placeholder: 'توضیحات (اختیاری)'
        });
        desInput.value = (e.meta && e.meta.des) || '';
    
        const Brow = OA(document.createElement('div'), {className: 'button-row m-top-1'});
        
        const saveBtn = OA(document.createElement('div'), {className: 'btn btn-model-3', innerHTML: 'Create'});
        saveBtn.addEventListener('click', async () => {
            saveBtn.innerHTML = '...';
            const updated = await savePlaylistMeta(id, {
                name: nameInput.value,
                des: desInput.value
            });
            if (!updated) {
                saveBtn.innerHTML = 'خطا / نام خالی';
                return;
            }
            RmvDBW();
            if (typeof softRefreshPlaylistPage === 'function') {
                softRefreshPlaylistPage(id);
            }
        });
    
        const cancelBtn = OA(document.createElement('div'), {className: 'btn btn-model-3', innerHTML: 'Cancel'});
        cancelBtn.addEventListener('click', () => {
            renderPlaylistSheetMenu(dbs, e, id, RmvDBW);
        });
        
        Brow.append(cancelBtn, saveBtn);
    
        dbs.append(nameInput, desInput,Brow);
    }
    
    async function savePlaylistMeta(playlistId, opts) {
        const pl = SN.playlist && SN.playlist[playlistId];
        if (!pl) return null;
    
        const name = String(opts.name != null ? opts.name : pl.name || '').trim();
        if (!name) return null;
    
        const des = opts.des != null
            ? String(opts.des).trim()
            : ((pl.meta && pl.meta.des) || '');
    
        pl.name = name;
        pl.url = slugifyPlaylistName(name);
        if (!pl.meta) pl.meta = {};
        if (des) pl.meta.des = des;
        else delete pl.meta.des;
    
        if (typeof persistPlaylist === 'function') persistPlaylist(pl);
        else SaveProfile();
    
        const n = Number(playlistId);
        const isLocal = pl.local === true || (n >= 1 && n <= LOCAL_PLAYLIST_MAX);
    
        if (!isLocal && SN.user?.loggedIn && SN.accessToken && isPlaylistOwner(pl) && !pl.system) {
            const j = await gja({
                a: 'update_playlist',
                playlist_id: playlistId,
                name: name,
                des: des
                // بدون act
            });
            if (!j || j.error) return null;
            if (j.playlist && typeof ingestPlaylistObject === 'function') {
                await ingestPlaylistObject(j.playlist);
                return SN.playlist[playlistId] || j.playlist;
            }
        }
        return pl;
    }

    async function togglePlaylistPublic(pl, id, btnEl) {
        if (!pl || pl.system || !isPlaylistOwner(pl)) return;
    
        const next = !pl.public;
        const prev = pl.public;
        btnEl.innerHTML = svg_cpl + '...';
    
        // لوکال فوری
        pl.public = next;
        persistPlaylist(pl);
    
        const n = Number(id);
        const isLocal = pl.local === true || (n >= 1 && n <= LOCAL_PLAYLIST_MAX);
    
        if (!isLocal && SN.user?.loggedIn && SN.accessToken) {
            const j = await gja({
                a: 'set_playlist_public',
                playlist_id: id,
                public: next
            });
            if (!j || j.error) {
                pl.public = prev;
                persistPlaylist(pl);
                btnEl.innerHTML = svg_cpl + (prev ? 'Public' : 'Private');
                return;
            }
            if (typeof j.public === 'boolean') pl.public = j.public;
            persistPlaylist(pl);
        }
    
        btnEl.innerHTML = svg_cpl + (pl.public ? 'Public' : 'Private');
    }
    
    function renderReportFrom(e){
        const ctx = OA(document.createElement('div'), { className: 'content' });
        return ctx;
    }

    function renderArtistToBW(e) {
        const tm1 = OA(document.createElement('div'), { className: 'content' });
        if (e.artists && e.artists.length) {
            tm1.appendChild(CRAL(e.artists));
        } else {
            tm1.append(
                OA(document.createElement('div'), {
                    className: 'text2',
                    innerHTML: 'هنرمندی نیست'
                })
            );
        }
        return tm1;
    }

    // ---- owners DB: SN.owners + localStorage key "ha_owner" ----
    // فقط وقتی id قبلاً نبود اضافه می‌شود (بدون overwrite تکراری)
    const HA_OWNER_LS_KEY = 'ha_owner';

    function ensureOwnersMap() {
        if (!SN.owners || typeof SN.owners !== 'object' || Array.isArray(SN.owners)) {
            SN.owners = {};
            try {
                const raw = localStorage.getItem(HA_OWNER_LS_KEY);
                if (raw) {
                    const parsed = JSON.parse(raw);
                    if (parsed && typeof parsed === 'object' && !Array.isArray(parsed)) {
                        SN.owners = parsed;
                    }
                }
            } catch (e) {}
        }
        // id=0 = Hamrahang — در لیست نام نشان داده نمی‌شود
        if (!SN.owners['0']) {
            SN.owners['0'] = { id: 0, name: 'Hamrahang', meta: {} };
        }
        return SN.owners;
    }

    function saveOwnersToLocal() {
        ensureOwnersMap();
        try {
            localStorage.setItem(HA_OWNER_LS_KEY, JSON.stringify(SN.owners));
        } catch (e) {}
    }

    function getOwner(pubId) {
        const id = Number(pubId) || 0;
        ensureOwnersMap();
        return SN.owners[String(id)] || null;
    }

    /** یک owner را فقط اگر قبلاً نبود اضافه می‌کند. true = اضافه شد */
    function putOwnerIfNew(o) {
        if (!o || o.id == null) return false;
        const id = Number(o.id);
        if (isNaN(id) || id < 0) return false;
        ensureOwnersMap();
        const key = String(id);
        if (SN.owners[key]) return false; // تکراری — skip
        const meta = (o.meta && typeof o.meta === 'object')
            ? o.meta
            : (o.photo ? { photo: String(o.photo) } : {});
        SN.owners[key] = {
            id: id,
            name: (id === 0) ? 'Hamrahang' : (o.name || ('User #' + id)),
            meta: meta
        };
        return true;
    }

    /** لیست owner — فقط جدیدها را merge می‌کند و در صورت تغییر LS را ذخیره می‌کند */
    function putOwners(list) {
        let added = 0;
        (list || []).forEach((o) => {
            if (putOwnerIfNew(o)) added++;
        });
        if (added > 0) saveOwnersToLocal();
        return added;
    }

    /**
     * از sources یک آیتم (song/video/...) ownerها را استخراج و دیتابیس می‌کند.
     * شکل سورس: { url, bit, owner: { id, name, meta? } } یا { user: id }
     */
    function collectOwnersFromItem(item) {
        if (!item || !Array.isArray(item.sources) || !item.sources.length) return 0;
        const batch = [];
        item.sources.forEach((s) => {
            if (!s) return;
            if (s.owner && typeof s.owner === 'object' && s.owner.id != null) {
                batch.push(s.owner);
            } else if (s.user != null) {
                // فقط id — نام بعداً با resolve یا از قبل در DB
                batch.push({ id: s.user, name: '' });
            }
        });
        return putOwners(batch);
    }


    /**
     * کلید تامب انر: اولویت meta.ico سپس meta.tmb
     */
        /**
     * انتخاب کلید تامب انر: اولویت meta.ico سپس meta.tmb
     * برمی‌گرداند { key, kind: 'ico'|'tmb' } یا null
     */
    function ownerMetaThumbKey(owner) {
        if (!owner || !owner.meta || typeof owner.meta !== 'object') return null;
        if (owner.meta.ico) {
            return { key: String(owner.meta.ico), kind: 'ico' };
        }
        if (owner.meta.tmb) {
            return { key: String(owner.meta.tmb), kind: 'tmb' };
        }
        return null;
    }

    /**
     * URL تامب انر.
     * فقط برای ico: سه حرف آخر = پسوند (u11210725ipng → u11210725i.png)
     * برای tmb: همیشه مثل قبل key + '.jpg' (سه حرف آخر حذف نمی‌شود)
     * ref می‌تواند رشتهٔ خام (legacy) یا خروجی ownerMetaThumbKey باشد
     */
    function ownerThumbUrl(ref) {
        if (ref == null || ref === '') return null;
        let key, kind;
        if (typeof ref === 'object' && ref.key != null) {
            key = String(ref.key).trim();
            kind = ref.kind || 'tmb';
        } else {
            key = String(ref).trim();
            kind = 'tmb';
        }
        if (!key) return null;
        if (/^https?:\/\//i.test(key)) return key;
        if (key.indexOf('.') >= 0) {
            return UT + key;
        }
        /* فقط ico: پسوند از سه حرف آخر */
        if (kind === 'ico' && key.length > 3) {
            const ext = key.slice(-3).toLowerCase();
            const base = key.slice(0, -3);
            if (base && /^[a-z0-9]+$/i.test(ext)) {
                return UT + base + '.' + ext;
            }
        }
        /* tmb و بقیه: همیشه .jpg — کلید کامل حفظ می‌شود */
        return UT + key + '.jpg';
    }


    /** owner id از یک سورس (object یا user id) */
    function sourceOwnerId(src) {
        if (!src) return 0;
        if (src.owner && typeof src.owner === 'object' && src.owner.id != null) {
            return Number(src.owner.id) || 0;
        }
        if (src.user != null) return Number(src.user) || 0;
        return 0;
    }

    async function resolveOwners(ids) {
        ensureOwnersMap();
        const need = [];
        const seen = {};
        (ids || []).forEach((raw) => {
            const id = Number(raw) || 0;
            if (id <= 0) return;
            if (seen[id]) return;
            seen[id] = true;
            if (!SN.owners[String(id)]) need.push(id);
        });
        if (!need.length) return SN.owners;
        try {
            const url = HP + '?_qjs=own&ids=' + need.join(',');
            const res = await fetch(url);
            if (res.ok) {
                const data = await res.json();
                if (data && Array.isArray(data.owners)) putOwners(data.owners);
            }
        } catch (err) {
            console.warn('[HA][resolveOwners]', err);
        }
        return SN.owners;
    }

    function bitBadgeClass(bit, isVideo) {
        const b = Number(bit) || 0;
        if (isVideo) {
            if (b >= 1024) return 'bit-badge bit-v-1024';
            if (b >= 720) return 'bit-badge bit-v-720';
            if (b >= 480) return 'bit-badge bit-v-480';
            return 'bit-badge bit-muted';
        }
        if (b >= 320) return 'bit-badge bit-a-320';
        if (b >= 128) return 'bit-badge bit-a-128';
        if (b >= 96) return 'bit-badge bit-a-96';
        return 'bit-badge bit-muted';
    }

    function formatBitLabel(bit, isVideo) {
        const b = Number(bit) || 0;
        if (!b) return '—';
        // ویدیو اغلب height/quality؛ صدا kbps
        if (isVideo && b >= 240) return String(b) + 'p';
        return String(b) + 'k';
    }

    /**
     * لیست سورس‌های دانلود داخل CRBW (مثل لیست هنرمند)
     * مرتب از بیشترین بیت به کمترین
     */
    async function renderDownloadSources(dbs, e, id, T, closeFn) {
        dbs.innerHTML = '';
        const wrap = OA(document.createElement('div'), { className: 'content download-sources' });
        const loading = OA(document.createElement('div'), {
            className: 'item text2',
            innerHTML: 'در حال بارگذاری سورس‌ها…'
        });
        wrap.append(loading);
        dbs.append(wrap);

        // اطمینان از لود کامل آیتم (sources)
        let item = e;
        try {
            if (!item || !Array.isArray(item.sources) || !item.sources.length) {
                if (T === 'song' || T === 'podcast') {
                    await gjs(['song', id]);
                    item = (SN.song && SN.song[id]) || (SN.podcast && SN.podcast[id]) || item;
                } else if (T === 'video' || T === 'musicvideo') {
                    await gjs(['video', id]);
                    item = (SN.video && SN.video[id]) || (SN.musicvideo && SN.musicvideo[id]) || item;
                }
            }
        } catch (err) {
            console.warn('[HA][renderDownloadSources] load item', err);
        }

        // ownerهای داخل sources را در DB محلی merge کن
        collectOwnersFromItem(item);

        const isVideo = (T === 'video' || T === 'musicvideo');
        let sources = (item && Array.isArray(item.sources)) ? item.sources.slice() : [];
        sources = sources.filter((s) => s && s.url);
        // بیت نزولی؛ در بیت یکسان original قبل از demo
        sources.sort((a, b) => {
            const bitDiff = (Number(b.bit) || 0) - (Number(a.bit) || 0);
            if (bitDiff !== 0) return bitDiff;
            const da = isDemoSource(a) ? 1 : 0;
            const db = isDemoSource(b) ? 1 : 0;
            return da - db;
        });

        // اگر owner فقط id داشت و در DB نبود، از API بگیر
        const missingIds = [];
        sources.forEach((s) => {
            const oid = sourceOwnerId(s);
            if (oid > 0 && !getOwner(oid)) missingIds.push(oid);
        });
        if (missingIds.length) await resolveOwners(missingIds);

        wrap.innerHTML = '';
        if (!sources.length) {
            wrap.append(
                OA(document.createElement('div'), {
                    className: 'item text2',
                    innerHTML: 'سورسی برای دانلود نیست'
                })
            );
            return;
        }

        const list = OA(document.createElement('div'), { className: 'download-source-list' });
        sources.forEach((src, i) => {
            const row = OA(document.createElement('div'), {
                className: 'download-source-row',
                title: src.url || ''
            });

            const oid = sourceOwnerId(src);
            // ترجیح: object داخل سورس، بعد DB
            let owner = (src.owner && typeof src.owner === 'object') ? src.owner : null;
            if (!owner || !owner.name) owner = getOwner(oid) || owner;

            // تامب
            const thumbBox = OA(document.createElement('div'), { className: 'ds-thumb' });
            const thumbUrl = ownerThumbUrl(ownerMetaThumbKey(owner));
            if (thumbUrl) {
                thumbBox.append(
                    OA(document.createElement('img'), {
                        className: 'rounded-circle',
                        src: thumbUrl,
                        alt: ''
                    })
                );
            } else {
                thumbBox.append(
                    OA(document.createElement('span'), {
                        className: 'placeholder rounded-circle',
                        innerHTML: svg_dons
                    })
                );
            }
            row.append(thumbBox);

            // نام owner؛ برای id=0 / بدون نام → برند دامنهٔ URL (نه نام آیتم)
            // اگر demo باشد: «نام - demo»
            const mid = OA(document.createElement('div'), { className: 'ds-meta' });
            let labelName = '';
            if (oid !== 0 && owner && owner.name) {
                labelName = String(owner.name).trim();
            }
            if (!labelName) {
                labelName = hostLabelFromUrl(src.url);
            }
            if (isDemoSource(src)) {
                labelName = labelName ? (labelName + ' - demo') : 'demo';
            }
            if (labelName) {
                mid.append(
                    OA(document.createElement('span'), {
                        className: 'ds-owner-name',
                        innerHTML: labelName
                    })
                );
            }
            row.append(mid);

            // بیت در انتها
            const bit = Number(src.bit) || 0;
            const bitEl = OA(document.createElement('span'), {
                className: bitBadgeClass(bit, isVideo),
                innerHTML: formatBitLabel(bit, isVideo)
            });
            row.append(bitEl);

            row.addEventListener('click', () => {
                const baseName = (item && item.name) ? String(item.name) : ('file-' + id);
                let artistName = '';
                if (item && item.artist) artistName = String(item.artist) + ' - ';
                else if (item && Array.isArray(item.artists) && item.artists[0] && item.artists[0].name) {
                    artistName = String(item.artists[0].name) + ' - ';
                }
                const ext = isVideo ? '.mp4' : '.mp3';
                const fileName = (artistName + baseName).replace(/[\\/:*?"<>|]+/g, '_') + ext;
                console.log('[HA][download]', {
                    sourceIndex: i,
                    bit: bit,
                    ownerId: oid,
                    label: labelName || null,
                    url: String(src.url).slice(0, 80)
                });
                downloadFile(src.url, fileName);
                if (typeof closeFn === 'function') closeFn();
            });

            list.append(row);
        });
        wrap.append(list);
    }
    
    function closeBottomSheet(onDone) {
        const DBW = MCLN.querySelector('.bottom-sheet-wrapper');
        if (!DBW) {
            if (typeof onDone === 'function') onDone();
            return;
        }
        DBW.classList.add('translate-to-down');
        setTimeout(() => {
            DBW.remove();
            if (typeof onDone === 'function') onDone();
        }, 500);
    }

    /**
     * sheet را می‌سازد یا همان قبلی را برمی‌گرداند (بدون انیمیشن دوباره)
     */
    function ensureBottomSheet(opts) {
        opts = opts || {};
    
        if (opts.forceNew) {
            const old = MCLN.querySelector('.bottom-sheet-wrapper');
            if (old) old.remove();
        }
    
        let dbw = MCLN.querySelector('.bottom-sheet-wrapper');
    
        if (!dbw) {
            dbw = OA(document.createElement('div'), {
                className: 'bottom-sheet-wrapper translate-to-down'
            });
    
            const dbc = OA(document.createElement('div'), { className: 'bottom-sheet-container' });
            const hed = OA(document.createElement('div'), { className: 'bottom-sheet-header' });
            const cnt = OA(document.createElement('div'), { className: 'bottom-sheet-content' });
            const dbs = OA(document.createElement('div'), { className: 'bottom-sheet-menu' });
            cnt.append(dbs);
    
            const btc = OA(document.createElement('div'), {
                className: 'bottom-sheet-close',
                innerHTML: 'Close'
            });
            btc.addEventListener('click', () => closeBottomSheet());
    
            dbc.append(hed, cnt, btc);
            dbw.append(dbc);
            MCLN.append(dbw);
    
            // انیمیشن ورود
            requestAnimationFrame(() => {
                requestAnimationFrame(() => {
                    dbw.classList.remove('translate-to-down');
                });
            });
        }
    
        const hed = dbw.querySelector('.bottom-sheet-header');
        const dbs = dbw.querySelector('.bottom-sheet-menu');
        const btc = dbw.querySelector('.bottom-sheet-close');
        if (btc) btc.classList.toggle('vis-none', !!opts.hideClose);
    
        return { dbw, hed, dbs };
    }
    
    function setSheetHeader(hed, e, T, fallbackTitle) {
        hed.innerHTML = '';
        if (!e) {
            const dtx = OA(document.createElement('div'), { className: 'texts' });
            dtx.append(
                OA(document.createElement('div'), {
                    innerHTML: fallbackTitle || 'Hamrahang'
                })
            );
            hed.append(dtx);
            return;
        }
    
        let TPS = svg_sng;
        if (T === 'playlist') TPS = svg_pls;
        if (T === 'artist') TPS = svg_sng; // یا آیکون خودت
    
        const daw = OA(document.createElement('div'), { className: 'artwork' });
        const dph = OA(document.createElement('div'), {
            className: 'placeholder',
            innerHTML: TPS
        });
        const thumb = resolveThumb(e);
        daw.append(dph);
        if (thumb) {
            daw.append(
                OA(document.createElement('img'), { src: UT + thumb + '.jpg' })
            );
        }
    
        const dtx = OA(document.createElement('div'), { className: 'texts' });
        dtx.append(OA(document.createElement('div'), { innerHTML: e.name || '' }));
    
        const artistRefs = Array.isArray(e.artists) ? e.artists : [];
        if (artistRefs.length) {
            const tx2 = OA(document.createElement('div'), {
                className: 'text2 artist artists-inline'
            });
            artistRefs.forEach((ref, j) => {
                const aid = typeof ref === 'object' ? ref.id : ref;
                const a = SN.artist && SN.artist[aid];
                if (!a) return;
                tx2.append(
                    OA(document.createElement('span'), { innerHTML: a.name })
                );
                if (j < artistRefs.length - 1) {
                    tx2.append(
                        OA(document.createElement('span'), { innerHTML: ' - ' })
                    );
                }
            });
            dtx.append(tx2);
        }
    
        hed.append(daw, dtx);
    }
    
    function renderItemSheetMenu(dbs, e, id, T, ctx, RmvDBW) {
        dbs.innerHTML = '';
        ctx = ctx || {};
    
        let url = HS;
        if (T === 'song' || T === 'podcast') url = HS;
        else if (T === 'album') url = HL;
        else if (T === 'artist') url = HA;
        else if (T === 'playlist') url = HPL;
        else if (T === 'video' || T === 'musicvideo') url = HV;
        else if (T === 'live') url = HLV;
    
        const artistList = [];
        let primaryArtistUrl = '';
        const artistRefs = Array.isArray(e.artists) ? e.artists : [];
        artistRefs.forEach((artistRef) => {
            const artistId = typeof artistRef === 'object' ? artistRef.id : artistRef;
            if (SN.artist && SN.artist[artistId]) {
                artistList.push(SN.artist[artistId]);
            }
        });
        if (artistList.length > 0) {
            primaryArtistUrl = artistList[0].url || '';
        }
    
        const nodes = [];
    
        const tm1 = OA(document.createElement('div'), {
            className: 'item',
            innerHTML: svg_cpl + (e.meta && e.meta.ncp != null ? e.meta.ncp + ' Plays' : 'Plays')
        });
        nodes.push(tm1);
        
        const isFav = IsFavorite(T, id);
    
        if (QUEUEABLE_TYPES.indexOf(T) !== -1) {
            
            const btnLike = OA(document.createElement('div'), {
                className: 'item',
                innerHTML: (isFav ? svg_lik2 : svg_lik) + (isFav ? 'Unlike' : 'Like')
            });
            btnLike.addEventListener('click', () => {
                const now = ToggleFavorite(T, id);
                btnLike.innerHTML = (now ? svg_lik2 : svg_lik) + (now ? 'Unlike' : 'Like');
                // sheet را باز بگذار تا وضعیت دیده شود
            });
            nodes.push(btnLike);

            const btnQ = OA(document.createElement('div'), {
                className: 'item',
                innerHTML: svg_a2p + 'Add to Queue'
            });
            btnQ.addEventListener('click', () => {
                addToPlayQueue(id, T);
                RmvDBW();
            });
            nodes.push(btnQ);
    
            const tm2 = OA(document.createElement('div'), {
                className: 'item',
                innerHTML: svg_a2p + 'Add to Playlist'
            });
            tm2.addEventListener('click', () => {
                // همان picker مشترک برای Song / Podcast / Video / Live
                CRBW(id, T, 'pls', ctx);
            });
            nodes.push(tm2);
        } else {
            const btnFav = OA(document.createElement('div'), {
                className: 'item',
                innerHTML:
                    (isFav ? svg_fav2_m : svg_fav_m) +
                    (isFav ? 'Following' : 'Follow')
            });
            btnFav.addEventListener('click', () => {
                const now = ToggleFavorite(T, id);
                btnFav.innerHTML =
                    (now ? svg_fav2_m : svg_fav_m) + (now ? 'Following' : 'Follow');
            });
            nodes.push(btnFav);
        }
    
        const containing = findPlaylistsContainingItem(id, T);
        if (containing.length) {
            const trm = OA(document.createElement('div'), {
                className: 'item',
                innerHTML: svg_r2p + 'Remove From Playlist'
            });
            trm.addEventListener('click', () => {
                if (ctx.playlistId && containing.map(Number).includes(Number(ctx.playlistId))) {
                    removeItemFromPlaylist(ctx.playlistId, id, T);
                    RmvDBW();
                    softRefreshPlaylistPage(ctx.playlistId);
                    return;
                }
                CRBW(id, T, 'rmpls', ctx);
            });
            nodes.push(trm);
        }
    
        // فقط اگر هنرمند دارد
        if (artistList.length > 0 || (Array.isArray(e.artists) && e.artists.length > 0)) {
            const tm3 = OA(document.createElement('div'), {
                className: 'item',
                innerHTML: svg_g2a + 'Go to artist'
            });
            tm3.addEventListener('click', () => {
                closeBottomSheet(() => {
                    CRBW(id, T, 'art', { fresh: true });
                });
            });
            nodes.push(tm3);
        }
    
        const tm4 = OA(document.createElement('div'), {
            className: 'item',
            innerHTML: svg_g2s + 'Go to ' + T
        });
        tm4.addEventListener('click', () => {
            RmvDBW();
            chp(T === 'live' ? liveRoute(e) : url + e.id + '/' + (T !== 'artist' ? primaryArtistUrl + '-' : '') + (e.url || ''));
        });
        nodes.push(tm4);
    
        // Download — فقط برای آیتم‌های قابل پخش؛ مثل Go to artist روی CRBW باز می‌شود
        if (PLAYABLE_TYPES.indexOf(T) !== -1) {
            const btnDon = OA(document.createElement('div'), {
                className: 'item',
                innerHTML: svg_don + 'Download'
            });
            btnDon.addEventListener('click', () => {
                closeBottomSheet(() => {
                    CRBW(id, T, 'don', { fresh: true });
                });
            });
            nodes.push(btnDon);
        }

        const btnShare = OA(document.createElement('div'), {
            className: 'item',
            innerHTML: svg_shr + 'Share'
        });
        nodes.push(btnShare);

        const Brp = OA(document.createElement('div'), { className: 'item', innerHTML: svg_inf + 'Report' });
        nodes.push(Brp);
        Brp.addEventListener('click', () => {
            RmvDBW();
            dbs.innerHTML = '';
            dbs.appendChild(renderReportFrom(id));
            return;
        });
    
        dbs.append(...nodes);
    }
    
    function showSyncPrompt(onDone) {
        CRBW(null, null, 'msg', {
            title: 'همگام‌سازی',
            render: (dbs, close) => {
                dbs.append(
                    OA(document.createElement('div'), {
                        className: 'item text2',
                        innerHTML:
                            'اطلاعات این دستگاه (علاقه‌مندی‌ها و پلی‌لیست‌ها) با حساب همگام شود؟ فقط موارد جدید اضافه می‌شوند؛ چیزی پاک نمی‌شود.'
                    })
                );
    
                const Brow = OA(document.createElement('div'), {
                    className: 'button-row m-top-1'
                });
                const btnNo = OA(document.createElement('div'), {
                    className: 'btn btn-model-3',
                    innerHTML: 'الان نه'
                });
                const btnYes = OA(document.createElement('div'), {
                    className: 'btn btn-model-3',
                    innerHTML: 'همگام‌سازی'
                });
    
                btnNo.addEventListener('click', () => {
                    close();
                    if (onDone) onDone(false);
                });
                btnYes.addEventListener('click', () => {
                    close();
                    if (onDone) onDone(true);
                });
    
                Brow.append(btnNo, btnYes);
                dbs.append(Brow);
            }
        });
    }
    
    function renderLyricPickerBW(dbs, e, id, T, closeFn) {
        const list = getItemLyricEntries(e).slice().sort((a, b) => {
            const la = String(a.lng || '').toLowerCase();
            const lb = String(b.lng || '').toLowerCase();
            return la.localeCompare(lb);
        });
        const wrap = OA(document.createElement('div'), { className: 'player-source-list' });
        if (!list.length) {
            wrap.append(OA(document.createElement('div'), {
                className: 'text2',
                innerHTML: 'No lyrics'
            }));
            dbs.append(wrap);
            return;
        }
        let cur = '';
        try { cur = String(GetSetting('lyricLang') || LyricsEngine.lang || '').toLowerCase(); } catch (err) {}
        list.forEach((entry, i) => {
            wrap.append(buildLyricLangRow(entry, i, cur, (code) => {
                selectLyricLang(code);
                if (typeof closeFn === 'function') closeFn();
            }));
        });
        dbs.append(wrap);
    }

    function CRBW(id, T, c, ctx) {

        ctx = ctx || {};
        c = c || null;
        
        const forceNew =
        !!ctx.fresh ||
        c === 'add' ||
        c === 'alert' ||
        c === 'msg' ||
        c === 'art' ||
        c === 'don' ||
        c === 'lyr' ||
        c === 'pls' ||
        c === 'rmpls' ||
        !c;
    
        // ---- حالت هشدار / پیام (کنسول برای کاربر) ----
        if (c === 'alert') {
            const { hed, dbs } = ensureBottomSheet({
                forceNew: true,
                hideClose: !!ctx.hideClose
            });
            setSheetHeader(hed, null, null, ctx.title || 'توجه');
        
            dbs.innerHTML = '';
            dbs.append(
                OA(document.createElement('div'), {
                    className: 'item text2',
                    innerHTML: ctx.message || ''
                })
            );
        
            const Brow = OA(document.createElement('div'), {
                className: 'button-row m-top-1'
            });
            const ok = OA(document.createElement('div'), {
                className: 'btn btn-model-3',
                innerHTML: ctx.okText || 'متوجه شدم'
            });
            ok.addEventListener('click', () => {
                closeBottomSheet();
                if (typeof ctx.onOk === 'function') ctx.onOk();
            });
            Brow.append(ok);
            dbs.append(Brow);
            return;
        }
        
        if (c === 'msg') {
            const { hed, dbs } = ensureBottomSheet({
                forceNew: true,
                hideClose: !!ctx.hideClose
            });
            setSheetHeader(hed, null, null, ctx.title || 'پیام');
        
            dbs.innerHTML = '';
        
            if (typeof ctx.render !== 'function') {
                dbs.append(
                    OA(document.createElement('div'), {
                        className: 'item text2',
                        innerHTML: 'محتوایی تعریف نشده'
                    })
                );
                return;
            }
        
            // dbs خالی + closeBottomSheet در اختیار سازنده
            ctx.render(dbs, closeBottomSheet);
            return;
        }
    
        // ---- ساخت پلی‌لیست: id می‌تواند null باشد ----
        if (T === 'playlist' && c === 'add') {
            const e = id != null && SN.playlist && SN.playlist[id] ? SN.playlist[id] : null;
            const { hed, dbs } = ensureBottomSheet({
                forceNew: true,
                hideClose: false
            });
            setSheetHeader(hed, e, 'playlist', 'پلی‌لیست جدید');
            renderCreatePlaylistForm(dbs, ctx.itemId || null, ctx.itemType || null, closeBottomSheet);
            return;
        }
    
        // ---- بقیه نیاز به موجودیت دارند ----
        if (id == null || !T || !SN[T] || !SN[T][id]) return;

        const e = SN[T][id];
        const { hed, dbs } = ensureBottomSheet({
            forceNew: forceNew,
            hideClose: !!ctx.hideClose
        });
        setSheetHeader(hed, e, T);
    
        // ----- route -----
        if (c === 'art') {
            dbs.innerHTML = '';
            dbs.appendChild(renderArtistToBW(e));
            ADE();
            return;
        }

        if (c === 'don') {
            dbs.innerHTML = '';
            renderDownloadSources(dbs, e, id, T, closeBottomSheet);
            return;
        }

        if (c === 'lyr') {
            dbs.innerHTML = '';
            renderLyricPickerBW(dbs, e, id, T, closeBottomSheet);
            return;
        }
    
        if (c === 'pls') {
            rebuildPlaylistPicker(dbs, id, T, closeBottomSheet);
            return;
        }
    
        if (c === 'rmpls') {
            // همان منطق قبلی remove-from-playlist در dbs
            renderRemoveFromPlaylistBody(dbs, id, T, ctx, closeBottomSheet);
            return;
        }
        
        if (T === 'playlist' && c === 'edit') {
            renderPlaylistEditForm(dbs, e, id, closeBottomSheet);
            return;
        }
    
        if (T === 'playlist' && c === 'del') {
            renderDeletePlaylistConfirm(dbs, id, closeBottomSheet);
            return;
        }
        
        if (T === 'playlist' && !c) {
            renderPlaylistSheetMenu(dbs, e, id, closeBottomSheet);
            return;
        }
    
        renderItemSheetMenu(dbs, e, id, T, ctx, closeBottomSheet);
        
        
    }

    function SrtBot(){
            
        const drs = OA(document.createElement("div"), {className: "download-dialog show_fadein"});
        const cnt = OA(document.createElement("div"), {className: "content"});
        const txt = OA(document.createElement("div"), {className: "texts"});
        cnt.append(txt);
        const tx1 = OA(document.createElement("div"), {className: "text1", innerHTML: "Start The Hamrahang First"});
        const btn = OA(document.createElement("div"), {className: "buttons m-top-1"});
        const bta = OA(document.createElement("a"), {className: "btn btn-sm btn-model-4", href: "https://t.me/HamrahangBot", target: "_blank", innerHTML: "Start App"});
        btn.append(bta);
        txt.append(tx1,btn);
        drs.append(cnt);
        MCLN.append(drs);
        
        const DRS = MCLN.querySelector(".download-dialog");
        const BSA = MCLN.querySelector(".download-dialog a.btn-sm");
        BSA.addEventListener("click", ()=>{
            setTimeout(function() {
                DRS.remove();
                window.Telegram.WebApp.close();
            }, 500);
        });
        
    }
    
    async function Send2TG(q) {

        await fetch(HP+'?_qjs=tg', {
            method: "POST",
            body: JSON.stringify({
                id:SN.user.id,
                q
            }),
            headers: {
                "Content-type": "application/json; charset=UTF-8"
            }
        })
        .then((response) => response.json())
        .then((j) => Res(j));
    }
   
    function downloadFile(urlOrData, name = 'file', type) {
        // url مستقیم سورس (حالت اصلی دانلود از لیست)
        if (typeof urlOrData === 'string' && /^https?:\/\//i.test(urlOrData)) {
            const a = document.createElement('a');
            a.href = urlOrData;
            a.setAttribute('download', name || 'file');
            a.target = '_blank';
            a.rel = 'noopener noreferrer';
            a.style.display = 'none';
            document.body.appendChild(a);
            a.click();
            setTimeout(() => { try { a.remove(); } catch (e) {} }, 1000);
            return;
        }
        // سازگاری با مسیر قدیمی CDN
        const anchor = document.createElement('a');
        const ext = type || '.mp3';
        anchor.setAttribute('href', CDNMP3 + name + ext);
        anchor.setAttribute('download', name);
        anchor.style.display = 'none';
        document.body.appendChild(anchor);
        anchor.click();
        setTimeout(() => { try { anchor.remove(); } catch (e) {} }, 1000);
    }
    
    function Res(j){
        
        if(j.ok==true){
            
            console.log(j);
            CRTM('Downloaded In Telegram');
            const DBW = MCLN.querySelector(".bottom-sheet-wrapper");
            DBW.classList.add("translate-to-down");
            setTimeout(function() {
                DBW.remove();
            }, 500);
            
            
            const drs = OA(document.createElement("div"), {className: "response-wrapper"});
            const spn = OA(document.createElement("span"), {innerHTML: "Sent to Telegram"});
            drs.append(spn);
            MCLN.append(drs);
            
            setTimeout(function() {
                drs.remove();
            }, 2000);
        }
        
    }    

    // فقط لینک تصویر/عنوان کارت‌های قابل پخش به این مسیر متصل می‌شوند.
    // کارت‌های مجموعه، هنرمند و لینک‌های فرعی عمداً از Auto Play خارج‌اند.
    function SetCardAutoPlayTarget(anchor, id, type, item, list) {
        if (!anchor || !item || !Array.isArray(list)) return;
        if (type !== 'song' && type !== 'podcast' &&
            type !== 'musicvideo' && type !== 'video' && type !== 'live') return;
        anchor._haAutoPlayTarget = { id: id, type: type, item: item, list: list };
    }

    function TryAutoPlayCard(target) {
        if (!target || target.id == null || !target.type) return false;
        const kind = playerKind(target.type, target.item);
        const settingKey = kind === 'video' ? 'videoAutoPlay' : 'audioAutoPlay';
        if (GetSetting(settingKey) !== true) return false;

        const P = ensurePlayer();
        const current = P.nowPlaying;
        // همان آیتم: صف دوباره ساخته نشود و پخش در حال اجرا Pause نشود.
        if (current && Number(current.id) === Number(target.id) &&
            current.type === target.type && current.player === kind) {
            const media = GetActiveMediaElement();
            if (media && media.paused && !P.waiting) TogglePlayPause();
            return true;
        }
        setPlayQueue(target.list, target.id, target.type);
        return true;
    }

    function ADE(){
        
        var AA = [];
        const ABox = document.querySelectorAll(".artist-box a");
        const ALnk = document.querySelectorAll(".artists a");
        const TBox = document.querySelectorAll(".item-box a");
        const TLin = document.querySelectorAll(".track-line a");
        const SAll = document.querySelectorAll(".section-header a");
        const MTab = document.querySelectorAll(".main-tabs a");
        const MENA = document.querySelectorAll(".menu a");
        const STab = document.querySelectorAll(".setting-tabs a");
        const SArt = document.querySelectorAll(".artists-list a");
        const MCAL = document.querySelectorAll(".main-container a");
        
        
        AA.push.apply(AA, MENA);
        AA.push.apply(AA, ABox);
        AA.push.apply(AA, ALnk);
        AA.push.apply(AA, TBox);
        AA.push.apply(AA, TLin);
        AA.push.apply(AA, MTab);
        AA.push.apply(AA, SAll);
        AA.push.apply(AA, STab);
        AA.push.apply(AA, SArt);
        AA.push.apply(AA, MCAL);
        
        
        
        const pH = document.querySelector(".navbar-m .menu").children[0];
        const pB = document.querySelector(".navbar-m .menu").children[1];
        const pS = document.querySelector(".navbar-m .menu").children[2];
        const pA = document.querySelector(".navbar-m .menu").children[3];
        const Arr_np = [pH,pB,pS];

        AA.push.apply(AA, Arr_np);

        //console.log(AA);

         for (const e of AA) {
             
        //     e.removeEventListener("click", chp(), false); // Succeeds
             
            if (e.getAttribute('listener') !== 'true') {
                e.setAttribute('listener', 'true');
                e.addEventListener("click", (h)=>{
                h.preventDefault();
                if (e._haAutoPlayTarget && TryAutoPlayCard(e._haAutoPlayTarget)) {
                    return false;
                }
                chp(e.href);
                return false;
                },false);

            }
        }
       
        AA = [];
    }

    function ECN(e) {
        e.cloneNode(true);
    }

    function FSRC() {    // SEARCH //
        var SCNT = document.querySelectorAll(".search-container");
        SCNT.forEach((e) =>{

            const SFM = e.querySelector("form");
            const SSB = e.querySelector("button");
            ECN(SFM);ECN(SSB);
            if (SSB.getAttribute('listener') !== 'true') {
                SSB.setAttribute('listener', 'true');
                SFM.addEventListener("submit",  (e) => { e.preventDefault();SRC_IN(SFM); }, false); 
                SSB.addEventListener("click",  (e) => {SRC_IN(SFM); }, false);
            }
        });
        
        function SRC_IN(f) {
                const q = f.querySelector("input").value;   
                const p = HSR+q;
                chp(p);
        }

    }
    
    // ===================== PLAYERS =====================
    
    // DOM مینی/مکس پلیر قبل از رفرنس‌ها
    try { CRMP(); } catch (e) {}
    try { CRMX(); } catch (e) {}
    try { CRDX(); } catch (e) {}
    const MinPly = document.querySelector('.minimize-player-wrapper');
    const MinPlyBtn = MinPly ? MinPly.querySelectorAll('.button') : [];
    const MinArt = MinPly ? MinPly.querySelector('.artwork') : null;
    const MinTxs = MinPly ? MinPly.querySelector('.texts') : null;
    const MinTx1 = MinPly ? MinPly.querySelector('.text1') : null;
    const MinTx2 = MinPly ? MinPly.querySelector('.text2') : null;
    const MinSkb = MinPly ? MinPly.querySelector('.seekbar') : null;
    
    const MaxPly = document.querySelector('.maximum-player-wrapper');
    const MaxMobPly = MaxPly ? MaxPly.querySelector('.maximum-player-mobile') : null;
    const MaxMobMin = MaxMobPly ? MaxMobPly.querySelector('.minimize') : null;
    const MaxArt = MaxMobPly ? MaxMobPly.querySelector('.artwork') : null;
    const MaxTx1 = MaxMobPly ? MaxMobPly.querySelector('.texts .text1') : null;
    const MaxTx2 = MaxMobPly ? MaxMobPly.querySelector('.texts .text2') : null;
    const MaxSkb = MaxMobPly ? MaxMobPly.querySelector('.seekbar input') : null;
    const MaxMobBtn = MaxMobPly ? MaxMobPly.querySelectorAll('.buttons .button') : [];
    const MaxTim = MaxMobPly ? MaxMobPly.querySelectorAll('.times span') : [];
    
    const MaxDeskPly = document.querySelector('.maximum-player-desktop');
    const MaxDeskArt = MaxDeskPly ? MaxDeskPly.querySelector('.artwork') : null;
    const MaxDeskTx1 = MaxDeskPly ? MaxDeskPly.querySelector('.text1') : null;
    const MaxDeskTx2 = MaxDeskPly ? MaxDeskPly.querySelector('.text2') : null;
    const MaxDeskOwnerThumb = MaxDeskPly ? MaxDeskPly.querySelector('.owner .owner-thumb') : null;
    
    const MaxDeskBtns = MaxDeskPly ? MaxDeskPly.querySelectorAll('.controll .button') : [];
    const MaxDeskDtls = MaxDeskPly ? MaxDeskPly.querySelectorAll('.details .button') : [];
    
    const MaxQue = document.querySelector('.maximum-player-queue');
    const MaxQueHdt = MaxQue ? MaxQue.querySelector('.header .title') : null;
    const MaxQueHdrBtns = MaxQue ? MaxQue.querySelectorAll('.header .buttons .button') : [];
    const MaxQueList = MaxQue ? MaxQue.querySelector('.track-line-queue-container') : null;
    const MaxQueCls = MaxQue ? MaxQue.querySelector('.bottom-sheet-close') : null;
    
    // ---- state یکجا ----
    function defaultPlayerState() {
        return {
            queue: [],
            queueIndex: -1,
            nowPlaying: null,
            repeat: 'off',
            shuffle: false,
            playedInShuffle: {},
            shuffleHistory: [],
            shuffleHistoryIndex: -1,
            skipAttempts: 0,
            playGen: 0,
            waiting: false
        };
    }
    
    function ensurePlayer() {
        if (!SN.player || typeof SN.player !== 'object' || Array.isArray(SN.player)) {
            SN.player = defaultPlayerState();
        }
        const P = SN.player;
        if (!Array.isArray(P.queue)) P.queue = [];
        if (typeof P.queueIndex !== 'number') P.queueIndex = -1;
        if (!P.playedInShuffle || typeof P.playedInShuffle !== 'object') P.playedInShuffle = {};
        if (!Array.isArray(P.shuffleHistory)) {P.shuffleHistory = [];}
        if (typeof P.shuffleHistoryIndex !== 'number') {P.shuffleHistoryIndex = -1;}
        if (P.repeat !== 'off' && P.repeat !== 'one' && P.repeat !== 'all') P.repeat = 'off';
        if (typeof P.shuffle !== 'boolean') P.shuffle = false;
        if (typeof P.skipAttempts !== 'number') P.skipAttempts = 0;
        if (typeof P.playGen !== 'number') P.playGen = 0;
        if (typeof P.waiting !== 'boolean') P.waiting = false;
        return P;
    }
    
    ensurePlayer(); // اول از همه
    ensureOwnersMap(); // بارگذاری ha_owner از localStorage به SN.owners
    
    // ---- queue ----
    function normalizeQueueRows(list, defaultType) {
    
        if (!Array.isArray(list) || !list.length) return [];
    
        const seen = {};
    
        return list
            .map((row, i) => {
    
                if (row && typeof row === 'object' && row.id != null) {
                    return {
                        id: row.id,
                        type: row.type || defaultType || 'song',
                        position: row.position != null ? row.position : i
                    };
                }
    
                return {
                    id: row,
                    type: defaultType || 'song',
                    position: i
                };
            })
            .filter((r) => QUEUEABLE_TYPES.indexOf(r.type || 'song') !== -1)
            .sort((a, b) => a.position - b.position)
            .filter((r) => {
    
                const key = queueItemKey(r);
    
                if (seen[key]) return false;
    
                seen[key] = true;
                return true;
            })
            .map((r, i) => ({
                id: r.id,
                type: r.type,
                position: i
            }));
    }

    function queueItemKey(row) {
        if (!row) return '';
        return String(row.type || 'song') + ':' + String(row.id);
    }
    
    function resetShuffleMemory() {
        const P = ensurePlayer();
        P.playedInShuffle = {};
        P.shuffleHistory = [];
        P.shuffleHistoryIndex = -1;
    }
    
    function onQueueReplaced() {
        const P = ensurePlayer();
        P.playGen++;
        setPlayerWaiting(false);
        P.skipAttempts = 0;
        resetShuffleMemory();
        return P.playGen;
    }
    
    function stopPlaybackForEmptyQueue() {
        const P = ensurePlayer();
    
        // باطل کردن درخواست‌های بارگذاری و پخش قبلی
        P.playGen++;
    
        const media = GetActiveMediaElement();
    
        // توقف و آزادسازی منبع فعلی
        if (media) {
            try {
                media.pause();
            } catch (e) {}
    
            try {
                media.removeAttribute('src');
                media.load();
            } catch (e) {}
        }
    
        // پاک‌سازی وضعیت پخش
        P.nowPlaying = null;
        P.queueIndex = -1;
        P.skipAttempts = 0;
        P._lastHistoryKey = null;
    
        // پاک‌سازی وضعیت انتظار
        setPlayerWaiting(false);
    
        // به‌روزرسانی رابط کاربری
        UpdateAllPlayButtons();
        CRQT();
    }
    
    function markPlayed(row) {
        if (!row) return;
    
        const P = ensurePlayer();
    
        if (!P.shuffle) return;
    
        const key = queueItemKey(row);
        let history = P.shuffleHistory;
        let cursor = P.shuffleHistoryIndex;
    
        if (!Array.isArray(history)) {
            history = [];
            P.shuffleHistory = history;
            P.shuffleHistoryIndex = -1;
        }
        
        /* اصلاح نشانگر نامعتبر بدون حذف تاریخچه قبلی */
        if (cursor < -1 || cursor >= history.length) {cursor = history.length - 1;}
        if (cursor === -1 && history.length > 0) {cursor = history.length - 1;}
        P.shuffleHistoryIndex = cursor;
        P.playedInShuffle[key] = true;
        if (cursor >= 0 && history[cursor] === key) {return;}
    
        /* برگشت به آیتم قبلی */
        if (cursor > 0 && history[cursor - 1] === key) {
            P.shuffleHistoryIndex = cursor - 1;
            return;
        }
    
        /* حرکت رو به جلو در تاریخچه */
        if (
            cursor >= 0 &&
            cursor + 1 < history.length &&
            history[cursor + 1] === key
        ) {
            P.shuffleHistoryIndex = cursor + 1;
            return;
        }
    
        /* آیتم جدید؛ حذف مسیر آینده */
        history = history.slice(0, cursor + 1);
        history.push(key);
    
        P.shuffleHistory = history;
        P.shuffleHistoryIndex = history.length - 1;
    }
    
    function recordPlayHistory(row) {
        if (!row || row.id == null) return;
        const type = row.type || 'song';
        if (PLAYABLE_TYPES.indexOf(type) === -1) return;
    
        const P = ensurePlayer();
        const key = queueItemKey(row);
        if (P._lastHistoryKey === key) return; // rebuffer / seek
        P._lastHistoryKey = key;
    
        pushPlayHistory(row.id, type);
    }
    
    /** پخش آلبوم/پلی‌لیست از کارت: فول کارت بگیر و صف بساز */
    async function playCollectionFromCard(itemOrId, type) {
        try {
            const T = (type || '').toLowerCase();
            if (T === 'album') {
                const e = await ULBM(['album', itemOrId]);
                if (!e) return false;
                const ids = Array.isArray(e.songs) ? e.songs : [];
                if (!ids.length) return false;
                const first = (typeof ids[0] === 'object' && ids[0]) ? ids[0].id : ids[0];
                await setPlayQueue(ids, first, 'song');
                return true;
            }
            if (T === 'playlist') {
                const e = await UPLS(['playlist', itemOrId]);
                if (!e) return false;
                const items = Array.isArray(e.items) ? e.items : [];
                if (!items.length) return false;
                const first = items[0].id != null ? items[0].id : items[0];
                await setPlayQueue(items, first, 'song');
                return true;
            }
        } catch (err) {
            console.error('playCollectionFromCard', err);
        }
        return false;
    }

    async function setPlayQueue(list, startId, defaultType) {
    
        const P = ensurePlayer();
    
        // قبل از جایگزینی صف، درخواست‌های قبلی را باطل کن.
        // این مرحله حتی برای صف خالی نیز ضروری است.
        onQueueReplaced();
    
        let rows = normalizeQueueRows(list, defaultType);
    
        // فقط آیتم‌های قابل پخش
        const beforeFilter = rows.length;
    
        rows = rows.filter(
            (r) => QUEUEABLE_TYPES.indexOf(r.type || 'song') !== -1
        );
    
        if (rows.length !== beforeFilter) {
            console.log('[HA][setPlayQueue] filtered non-playable', {
                before: beforeFilter,
                after: rows.length
            });
        }
    
        // بازسازی position بعد از فیلتر
        rows.forEach((r, i) => {
            r.position = i;
        });
    
        // جایگزینی صف
        P.queue = rows;
    
        // تعیین آیتم شروع
        let idx = 0;
    
        if (startId != null) {
    
            const found = rows.findIndex(
                (r) => Number(r.id) === Number(startId)
            );
    
            if (found >= 0) {
                idx = found;
            } else {
                console.log(
                    '[HA][setPlayQueue] startId not found, fallback 0',
                    { startId }
                );
            }
        }
    
        P.queueIndex = rows.length ? idx : -1;
    
        CRQT();
    
        // صف خالی: پخش قبلی هم باید متوقف شود.
        if (P.queueIndex < 0) {
    
            console.log(
                '[HA][setPlayQueue] empty queue, stop current playback'
            );
    
            stopPlaybackForEmptyQueue();
    
            return rows;
        }
    
        const row = rows[P.queueIndex];
        const np = P.nowPlaying;
    
        // بررسی اینکه همان آیتم در همان موقعیت در حال پخش است
        const already = !!(
            np &&
            Number(np.id) === Number(row.id) &&
            np.type === row.type &&
            Number(np.index) === Number(P.queueIndex)
        );
    
        if (already) {
    
            // هماهنگ کردن نسل آیتم جاری با نسل جدید
            np.playGen = P.playGen;
    
            console.log(
                '[HA][setPlayQueue] same item → TogglePlayPause',
                {
                    id: row.id,
                    type: row.type
                }
            );
    
            TogglePlayPause();
    
            return rows;
        }
    
        // شروع پخش آیتم انتخاب‌شده
        await playQueueAt(P.queueIndex);
        return rows;
    }
    
    function addToPlayQueue(itemId, itemType) {
        const P = ensurePlayer();
        const type = itemType || 'song';
        if (QUEUEABLE_TYPES.indexOf(type) === -1) return false;
        if (P.queue.some((r) => Number(r.id) === Number(itemId) && r.type === type)) return false;
        P.queue.push({ id: itemId, type, position: P.queue.length });
        CRQT();
        return true;
    }
    
    function removeFromPlayQueue(itemId, itemType) {
        const P = ensurePlayer();
    
        if (!P.queue.length) return false;
    
        const type = itemType || 'song';
    
        // اندیس آیتمی که قرار است حذف شود
        const wasIndex = P.queue.findIndex(
            (r) => Number(r.id) === Number(itemId) &&
                   r.type === type
        );
    
        if (wasIndex < 0) return false;
    
        // آیتم هدف فعلی صف را قبل از تغییر نگه می‌داریم.
        // ممکن است پخش آن هنوز در مرحله دریافت اطلاعات باشد.
        const oldQueueIndex = P.queueIndex;
        const targetRow = P.queue[oldQueueIndex] || null;
        const removedRow = P.queue[wasIndex];
    
        // آیا درخواست بارگذاری آیتم هدف هنوز در حال اجراست؟
        const hadPendingLoad = !!(
            P.waiting &&
            (!P.nowPlaying || P.nowPlaying.playGen !== P.playGen)
        );
    
        // آیا آیتم حذف‌شده همان آیتم هدف صف است؟
        const removedTarget = targetRow === removedRow;
    
        // حذف آیتم
        P.queue.splice(wasIndex, 1);
    
        // بازسازی position
        P.queue.forEach((r, i) => {
            r.position = i;
        });
    
        // پاک‌سازی حافظه Shuffle برای آیتم حذف‌شده
        const removedKey = queueItemKey(removedRow);
        
        delete P.playedInShuffle[removedKey];
        
        const history = P.shuffleHistory || [];
        
        for (let h = history.length - 1; h >= 0; h--) {
            if (history[h] === removedKey) {
                history.splice(h, 1);
        
                if (h <= P.shuffleHistoryIndex) {
                    P.shuffleHistoryIndex--;
                }
            }
        }
        
        P.shuffleHistory = history;
        
        if (!history.length) {
            P.shuffleHistoryIndex = -1;
        } else if (P.shuffleHistoryIndex >= history.length) {
            P.shuffleHistoryIndex = history.length - 1;
        }
    
        // اگر صف خالی شد، پخش را کاملاً متوقف کن.
        if (!P.queue.length) {
            stopPlaybackForEmptyQueue();
            return true;
        }
    
        // پیدا کردن موقعیت جدید آیتم هدف قبلی
        let nextIndex = -1;
    
        if (targetRow && !removedTarget) {
            nextIndex = P.queue.findIndex(
                (r) => r === targetRow
            );
        }
    
        // اگر آیتم هدف جاری حذف شده، آیتم بعدی در همان موقعیت
        // انتخاب می‌شود؛ اگر آخرین آیتم بوده، آیتم قبلی انتخاب می‌شود.
        if (removedTarget || nextIndex < 0) {
            nextIndex = Math.min(
                Math.max(oldQueueIndex, 0),
                P.queue.length - 1
            );
        }
    
        P.queueIndex = nextIndex;
    
        // اگر آیتم جاری حذف نشده، اندیس metadata را همگام کن.
        if (
            !removedTarget &&
            targetRow &&
            P.nowPlaying &&
            Number(P.nowPlaying.id) === Number(targetRow.id) &&
            P.nowPlaying.type === targetRow.type
        ) {
            P.nowPlaying.index = nextIndex;
        }
    
        CRQT();
    
        // حذف آیتم جاری:
        // پخش قبلی را متوقف کن و آیتم جایگزین را شروع کن.
        if (removedTarget) {
            const media = GetActiveMediaElement();
    
            if (media) {
                try {
                    media.pause();
                } catch (e) {}
            }
    
            P._lastHistoryKey = null;
            P.skipAttempts = 0;
    
            playQueueAt(nextIndex);
    
            return true;
        }
    
        if (
            hadPendingLoad &&
            nextIndex !== oldQueueIndex
        ) {
            playQueueAt(nextIndex);
        }
            
        return true;
    }
    
    function moveInPlayQueue(itemId, itemType, dir) {
        const P = ensurePlayer();
        const oldQueueIndex = P.queueIndex;

        if (!P.queue.length) return false;
    
        const type = itemType || 'song';
    
        // موقعیت آیتمی که کاربر می‌خواهد جابه‌جا کند
        const idx = P.queue.findIndex(
            (r) => Number(r.id) === Number(itemId) &&
                   r.type === type
        );
    
        if (idx < 0) return false;
    
        const direction = Number(dir);
    
        if (direction !== -1 && direction !== 1) {
            return false;
        }
    
        const j = idx + direction;
    
        // جلوگیری از خروج از محدوده صف
        if (j < 0 || j >= P.queue.length) {
            return false;
        }
    
        // هدف فعلی صف را قبل از جابه‌جایی نگه می‌داریم.
        const targetRow = P.queue[P.queueIndex] || null;
    
        // آیا بارگذاری هدف فعلی هنوز تمام نشده؟
        const hadPendingLoad = !!(
            P.waiting &&
            (!P.nowPlaying || P.nowPlaying.playGen !== P.playGen)
        );
    
        // جابه‌جایی دو آیتم
        const tmp = P.queue[idx];
    
        P.queue[idx] = P.queue[j];
        P.queue[j] = tmp;
    
        // بازسازی position
        P.queue.forEach((r, i) => {
            r.position = i;
        });
    
        // پیدا کردن موقعیت جدید آیتم هدف صف
        let nextIndex = -1;
    
        if (targetRow) {
            nextIndex = P.queue.findIndex(
                (r) => r === targetRow
            );
        }
    
        if (nextIndex >= 0) {
            P.queueIndex = nextIndex;
    
            // همگام‌سازی metadata آیتم جاری
            if (
                P.nowPlaying &&
                Number(P.nowPlaying.id) === Number(targetRow.id) &&
                P.nowPlaying.type === targetRow.type
            ) {
                P.nowPlaying.index = nextIndex;
            }
        }
    
        CRQT();
        
        if (
            hadPendingLoad &&
            nextIndex >= 0 &&
            nextIndex !== oldQueueIndex
        ) {
            playQueueAt(nextIndex);
        }
    
        return true;
    }

    
    /**
     * رندر مشترک صف پخش
     * @param {HTMLElement} container
     * @param {{ compact?: boolean }} [opts]
     */

    function formatQueueDate(meta) {
        if (!meta) return '';
        const raw = meta.rls || meta.bd || '';
        if (!raw) return '';
        // already YYYY-MM-DD
        if (/^\d{4}-\d{2}-\d{2}/.test(raw)) return String(raw).slice(0, 10);
        const d = new Date(raw);
        if (isNaN(d.getTime())) return String(raw).slice(0, 10);
        const y = d.getFullYear();
        const m = String(d.getMonth() + 1).padStart(2, '0');
        const day = String(d.getDate()).padStart(2, '0');
        return y + '-' + m + '-' + day;
    }

    /** مدت ثابت ترک از meta.dur (ثانیه) — برای لیست‌ها و کیو */
    function formatQueueDuration(meta) {
        if (!meta) return '';
        let sec = meta.dur;
        if (sec == null || sec === '') return '';
        sec = Number(sec);
        if (!Number.isFinite(sec) || sec < 0) return '';
        // اگر اشتباهاً میلی‌ثانیه بود
        if (sec > 100000) sec = Math.round(sec / 1000);
        return FormatTime(sec);
    }

    function itemDurationText(item) {
        if (!item) return '';
        if (item.meta) return formatQueueDuration(item.meta);
        return formatQueueDuration(item);
    }

    /** نام‌های فرعی آیتم (غیر از name اصلی) با جداکننده - */
    function itemAltNamesHtml(item) {
        if (!item) return '';
        const primary = (item.name || '').trim().toLowerCase();
        const alts = [];
        if (item.names && typeof item.names === 'object') {
            Object.keys(item.names).forEach((k) => {
                const v = String(item.names[k] || '').trim();
                if (!v) return;
                if (v.toLowerCase() === primary) return;
                if (alts.indexOf(v) === -1) alts.push(v);
            });
        }
        if (!alts.length) return '';
        return '<span class="alt-names"> - ' + alts.join(' - ') + '</span>';
    }

    function renderQueueItems(container, opts) {
        if (!container) return;
        opts = opts || {};
        const compact = !!opts.compact;
        const P = ensurePlayer();
        const ar = P.queue || [];
        container.innerHTML = '';
        if (!ar.length) {
            if (compact) {
                container.append(OA(document.createElement('div'), {
                    className: 'text2',
                    innerHTML: 'Queue is empty'
                }));
            }
            return;
        }

        ar.forEach((row, qi) => {
            const type = row.type || 'song';
            let item = null;
            let itemUrl = HS;
            if (type === 'song') { item = SN.song && SN.song[row.id]; itemUrl = HS; }
            else if (type === 'podcast') { item = SN.podcast && SN.podcast[row.id]; itemUrl = HS; }
            else if (type === 'musicvideo') { item = SN.musicvideo && SN.musicvideo[row.id]; itemUrl = HV; }
            else if (type === 'video') { item = SN.video && SN.video[row.id]; itemUrl = HV; }
            else if (type === 'live') { item = SN.live && SN.live[row.id]; itemUrl = liveRoute(item); }
            if (!item) return;

            const artistList = [];
            let primaryArtistUrl = '';
            (Array.isArray(item.artists) ? item.artists : []).forEach((ref) => {
                const aid = typeof ref === 'object' ? ref.id : ref;
                if (SN.artist && SN.artist[aid]) artistList.push(SN.artist[aid]);
            });
            if (artistList.length) primaryArtistUrl = artistList[0].url || '';
            const detailHref = type === 'live' ? liveRoute(item) : itemUrl + item.id + '/' + primaryArtistUrl + '-' + (item.url || '');

            const isCurrent =
                P.queueIndex >= 0 &&
                P.queue[P.queueIndex] &&
                Number(P.queue[P.queueIndex].id) === Number(row.id) &&
                P.queue[P.queueIndex].type === type;

            if (compact) {
                const rowEl = OA(document.createElement('div'), {
                    className: 'player-queue-row' + (isCurrent ? ' playing' : '')
                });
                const num = OA(document.createElement('div'), { className: 'pq-num' });
                num.innerHTML = isCurrent ? svg_eql : String(qi + 1);
                rowEl.append(num);

                const thumb = OA(document.createElement('div'), { className: 'pq-thumb' });
                let tmb = item.meta ? (type === 'live' && liveMediaType(item) === 'video' ? (item.meta.tmv || item.meta.tmb) : item.meta.tmb) : null;
                if (!tmb && artistList.length === 1 && artistList[0].meta) tmb = artistList[0].meta.tmb || null;
                if (tmb) thumb.append(OA(document.createElement('img'), { src: UT + tmb + '.jpg', alt: '' }));
                else thumb.append(OA(document.createElement('span'), { className: 'placeholder', innerHTML: type === 'live' ? svg_liv : svg_sng }));
                const playIdx = () => {
                    const idx = P.queue.findIndex((r) => Number(r.id) === Number(row.id) && r.type === type);
                    if (idx >= 0) playQueueAt(idx);
                };
                thumb.addEventListener('click', playIdx);
                rowEl.append(thumb);

                const meta = OA(document.createElement('div'), { className: 'pq-meta' });
                meta.append(OA(document.createElement('div'), {
                    className: 'n1',
                    innerHTML: (item.name || '') + itemAltNamesHtml(item)
                }));
                const aNames = type === 'live' ? ((item.owner && item.owner.name) || '') : artistList.map((a) => a.name).filter(Boolean).join(' - ');
                if (aNames) meta.append(OA(document.createElement('div'), { className: 'n2', innerHTML: aNames }));
                meta.addEventListener('click', playIdx);
                rowEl.append(meta);

                // ستون تاریخ و مدت — عرض ثابت برای هم‌ترازی
                rowEl.append(OA(document.createElement('div'), {
                    className: 'pq-date',
                    innerHTML: formatQueueDate(item.meta) || '&nbsp;'
                }));
                rowEl.append(OA(document.createElement('div'), {
                    className: 'pq-dur',
                    innerHTML: formatQueueDuration(item.meta) || '&nbsp;'
                }));

                const acts = OA(document.createElement('div'), { className: 'pq-actions' });
                const btnUp = OA(document.createElement('div'), { className: 'more-btn', innerHTML: svg_aup, title: 'Up' });
                btnUp.addEventListener('click', (ev) => { ev.stopPropagation(); moveInPlayQueue(row.id, type, -1); });
                const btnDown = OA(document.createElement('div'), { className: 'more-btn', innerHTML: svg_adw, title: 'Down' });
                btnDown.addEventListener('click', (ev) => { ev.stopPropagation(); moveInPlayQueue(row.id, type, +1); });
                acts.append(btnUp, btnDown);
                rowEl.append(acts);

                const rm = OA(document.createElement('div'), { className: 'pq-remove', innerHTML: 'Remove' });
                rm.addEventListener('click', (ev) => { ev.stopPropagation(); removeFromPlayQueue(row.id, type); });
                rowEl.append(rm);

                container.append(rowEl);
                return;
            }

            // full track-line (max queue)
            const el = OA(document.createElement('div'), {
                className: 'track-line' + (isCurrent ? ' playing' : '')
            });
            const ela = OA(document.createElement('a'), {
                href: detailHref
            });
            const artwork = OA(document.createElement('div'), { className: 'artwork ratio ' + (type === 'live' && liveMediaType(item) === 'video' ? 'ratio-16x9' : 'ratio-1x1') });
            artwork.append(OA(document.createElement('span'), { className: 'placeholder' }));
            let tmb2 = item.meta ? (type === 'live' && liveMediaType(item) === 'video' ? (item.meta.tmv || item.meta.tmb) : item.meta.tmb) : null;
            if (!tmb2 && artistList.length === 1 && artistList[0].meta) tmb2 = artistList[0].meta.tmb || null;
            if (tmb2) artwork.append(OA(document.createElement('img'), { src: UT + tmb2 + '.jpg' }));
            ela.append(artwork);

            const dpl = OA(document.createElement('div'), {
                className: 'play',
                innerHTML: isCurrent ? svg_eql : svg_ply
            });
            dpl.addEventListener('click', () => {
                const idx = P.queue.findIndex((r) => Number(r.id) === Number(row.id) && r.type === type);
                if (idx >= 0) playQueueAt(idx);
            });

            const dst = OA(document.createElement('div'), { className: 'texts' });
            const det = OA(document.createElement('div'), { className: 'title' });
            const titleA = OA(document.createElement('a'), {
                draggable: 'false',
                href: detailHref,
                innerHTML: (item.name || '') + itemAltNamesHtml(item)
            });
            det.append(titleA);
            const dt2 = OA(document.createElement('div'), { className: 'text2 artist artists-inline' });
            if (type === 'live') {
                if (item.owner && item.owner.name) dt2.append(OA(document.createElement('span'), { innerHTML: item.owner.name }));
            } else {
                artistList.forEach((artistObj, j) => {
                    const artL = OA(document.createElement('a'), {
                        href: HA + artistObj.id + '/' + (artistObj.url || '')
                    });
                    artL.append(OA(document.createElement('span'), { innerHTML: artistObj.name }));
                    dt2.append(artL);
                    if (j < artistList.length - 1) dt2.append(OA(document.createElement('span'), { innerHTML: ' - ' }));
                });
            }
            dst.append(det, dt2);

            const dmt = OA(document.createElement('div'), { className: 'meta' });
            dmt.append(
                OA(document.createElement('div'), {
                    className: 'date',
                    innerHTML: formatQueueDate(item.meta) || ''
                }),
                OA(document.createElement('div'), {
                    className: 'duration',
                    innerHTML: formatQueueDuration(item.meta) || ''
                })
            );
            const dbr = OA(document.createElement('div'), { className: 'btn btn-model-6', innerHTML: 'Remove' });
            dbr.addEventListener('click', () => removeFromPlayQueue(row.id, type));
            dmt.append(dbr);

            const dma = OA(document.createElement('div'), { className: 'more-arrow' });
            const btnUp2 = OA(document.createElement('div'), { className: 'more-btn', innerHTML: svg_aup });
            btnUp2.addEventListener('click', () => moveInPlayQueue(row.id, type, -1));
            const btnDown2 = OA(document.createElement('div'), { className: 'more-btn', innerHTML: svg_adw });
            btnDown2.addEventListener('click', () => moveInPlayQueue(row.id, type, +1));
            dma.append(btnUp2, btnDown2);

            const mor = OA(document.createElement('div'), { className: 'more', innerHTML: svg_dot });
            mor.addEventListener('click', () => CRBW(item.id, type, null, { queue: true }));

            el.append(ela, dpl, dst, dmt, dma, mor);
            container.append(el);
        });
    }

    function CRQT() {
        const P = ensurePlayer();
        const ar = P.queue || [];
        if (MaxQueHdt) MaxQueHdt.innerHTML = 'Next Playing (' + ar.length + ')';
        if (MaxQueList) renderQueueItems(MaxQueList, { compact: false });

        // رفرش پنل پلیر اگر روی تب queue است
        if (P._playerPanelMode === 'queue') {
            const body = document.getElementById('player-panel-body');
            const title = document.getElementById('player-panel-title');
            if (title) title.innerHTML = 'Next Playing (' + ar.length + ')';
            if (body) {
                body.innerHTML = '';
                renderPlayerQueuePanel(body);
            }
        }
    }

    // ---- media helpers ----
    function playerKind(type, item) {
        if (type === 'live') return liveMediaType(item) === 'video' ? 'video' : 'audio';
        return (type === 'video' || type === 'musicvideo') ? 'video' : 'audio';
    }
    
    function GetActiveMediaElement() {
        const P = ensurePlayer();
        if (P.nowPlaying && P.nowPlaying.player === 'video') return Video;
        return Audio;
    }
    
    function FormatTime(seconds) {
        if (!seconds || isNaN(seconds) || seconds < 0) return '0:00';
        const m = Math.floor(seconds / 60);
        const s = Math.floor(seconds % 60);
        return m + ':' + (s < 10 ? '0' : '') + s;
    }
    
    function getItemFromQueueRow(row) {
        if (!row) return null;
        const t = row.type || 'song';
        if (t === 'live' && SN.live && SN.live[row.id]) return SN.live[row.id];
        if (t === 'song' && SN.song && SN.song[row.id]) return SN.song[row.id];
        if (t === 'podcast' && SN.podcast && SN.podcast[row.id]) return SN.podcast[row.id];
        if (t === 'musicvideo' && SN.musicvideo && SN.musicvideo[row.id]) return SN.musicvideo[row.id];
        if (t === 'video' && SN.video && SN.video[row.id]) return SN.video[row.id];
        if ((t === 'song' || t === 'podcast') && SN.song && SN.song[row.id]) return SN.song[row.id];
        if ((t === 'song' || t === 'podcast') && SN.podcast && SN.podcast[row.id]) return SN.podcast[row.id];
        if ((t === 'video' || t === 'musicvideo') && SN.musicvideo && SN.musicvideo[row.id]) return SN.musicvideo[row.id];
        if ((t === 'video' || t === 'musicvideo') && SN.video && SN.video[row.id]) return SN.video[row.id];
        return null;
    }
    
    async function ensureQueueItemLoaded(row) {
        let item = getItemFromQueueRow(row);
        if (item && Array.isArray(item.sources) && item.sources.length) {
            collectOwnersFromItem(item);
            return item;
        }
        const t = row.type || 'song';
        try {
            if (t === 'song' || t === 'podcast') await gjs(['song', row.id]);
            else if (t === 'live') await gjs(['live', row.id]);
            else await gjs(['video', row.id]);
        } catch (e) {
            console.warn('ensureQueueItemLoaded', e);
        }
        item = getItemFromQueueRow(row);
        if (item) collectOwnersFromItem(item);
        return item;
    }
    
    function UpdateAllPlayButtons() {
        const P = ensurePlayer();
        const np = P.nowPlaying;
        const waiting = !!P.waiting;
        const buffering = !!(np && np.isBuffering);
        const playing = !!(np && np.isPlaying && !waiting);
        const npId = np && np.id != null ? Number(np.id) : null;
    
        const base = playing ? svg_paus : svg_plys;
        const baseMini = playing ? svg_pus : svg_ply;

        const showSpin = !!P.waiting || !!(np && np.isBuffering);
        const icon = showSpin ? base + '<i class="wlap"></i>' : base;
        const iconMini = showSpin ? baseMini + '<i class="wlap"></i>' : baseMini;
    
        document.querySelectorAll('.play-pause').forEach((btn) => {
            // دکمهٔ صفحه/کارت با data-item-id فقط وقتی با nowPlaying یکی است آپدیت می‌شود
            const scoped = btn.getAttribute('data-item-id');
            if (scoped != null && scoped !== '') {
                const same = npId != null && Number(scoped) === npId;
                if (!same) {
                    btn.innerHTML = svg_plys;
                    btn.classList.remove('loading', 'is-playing');
                    return;
                }
            }
            btn.innerHTML = icon;
            btn.classList.toggle('loading', showSpin || buffering);
            btn.classList.toggle('is-playing', playing);
        });

        // لیست‌ها (CRGL/CRGC/CRSC/صفحه پلی‌لیست): .play با _itemId / _itemType
        // بدون data-* در HTML — مثل کیو: ترک فعلی → svg_eql
        const npType = np && np.type ? np.type : null;
        document.querySelectorAll('.play').forEach((btn) => {
            if (btn._itemId == null) return;
            // دکمه‌های کیو پلیر را CRQT خودش می‌سازد؛ اگر _fromQueue بود رد شو
            if (btn._fromQueue) return;
            const sameId = npId != null && Number(btn._itemId) === npId;
            const sameType = !btn._itemType || !npType || btn._itemType === npType;
            const isCurrent = sameId && sameType;
            const next = isCurrent ? svg_eql : svg_ply;
            if (btn.innerHTML !== next) btn.innerHTML = next;
        });
    
        if (MinPlyBtn && MinPlyBtn[1]) {
            MinPlyBtn[1].innerHTML = iconMini;
            MinPlyBtn[1].classList.toggle('loading', showSpin || buffering);
        }
    
        setArtSpinning(playing && !waiting && !buffering);
    }
    

    /**
     * LyricsEngine — موتور مشترک LRC / متن ثابت
     * داده از item.lyrics[]: { lng, knd, fmt, src, body }
     * خروجی: mount روی چند container با کلاس .ha-lrc
     */

    /**
     * برچسب زبان برای UI
     * mode: 'short' => Fa | 'full' => Fa - فارسی | 'native' => فارسی
     */
    function langLabel(code, mode) {
        mode = mode || 'short';
        const raw = String(code || '').trim();
        if (!raw) return mode === 'full' ? '—' : '';
        const low = raw.toLowerCase().replace(/_/g, '-');
        const primary = low.split('-')[0];
        const MAP = {
            fa: { short: 'Fa', native: 'فارسی' },
            en: { short: 'En', native: 'English' },
            ar: { short: 'Ar', native: 'العربية' },
            tr: { short: 'Tr', native: 'Türkçe' },
            ku: { short: 'Ku', native: 'کوردی' },
            ckb: { short: 'Ku', native: 'کوردی' },
            de: { short: 'De', native: 'Deutsch' },
            fr: { short: 'Fr', native: 'Français' },
            es: { short: 'Es', native: 'Español' },
            ru: { short: 'Ru', native: 'Русский' },
            hi: { short: 'Hi', native: 'हिन्दी' },
            ur: { short: 'Ur', native: 'اردو' },
            az: { short: 'Az', native: 'Azərbaycan' },
            ps: { short: 'Ps', native: 'پښتو' }
        };
        const hit = MAP[primary] || {
            short: primary.charAt(0).toUpperCase() + primary.slice(1, 2).toLowerCase(),
            native: raw
        };
        if (mode === 'native') return hit.native;
        if (mode === 'full') return hit.short + ' - ' + hit.native;
        return hit.short;
    }

    function getItemLyricEntries(item) {
        if (!item || !Array.isArray(item.lyrics)) return [];
        return item.lyrics.filter((x) => x && x.body);
    }

    function selectLyricLang(lng) {
        const code = String(lng || '').trim();
        try { SetSetting('lyricLang', code); } catch (e) {}
        try { LyricsEngine.lang = code || LyricsEngine.lang || 'fa'; } catch (e) {}
        const P = ensurePlayer();
        const item = P.nowPlaying && P.nowPlaying.item;
        if (!item) return;
        try {
            LyricsEngine.loadFromItem(item, code || null);
            LyricsEngine.mountDefaults(item);
            CRML(item);
            const media = GetActiveMediaElement();
            LyricsEngine.sync(media ? (media.currentTime || 0) : 0);
        } catch (e) {}
    }

    function applyPlayerLyricsVisibility() {
        const settings = LyricsEngine.getMainSettings();
    
        const stage = document.getElementById('media-stage-lyric');
        if (!stage) return;
    
        stage.classList.toggle('is-hidden', !settings.enabled);
        stage.dataset.open = settings.enabled ? '1' : '0';
        
        const P = ensurePlayer();

        if (P.inlineVideo) {
            syncInlineVideoLyrics(
                P.nowPlaying && P.nowPlaying.item
            );
        }
    
        const btn = document.getElementById('lyric');
        if (btn) {
            btn.classList.remove('active');
        }
    }
    
    function syncInlineVideoLyrics(item) {
        const P = ensurePlayer();
        const iv = P.inlineVideo;
    
        if (!iv || !iv.videoSlot) return;
    
        let box = iv.videoSlot.querySelector('.video-inline-lyrics');
    
        if (!box) {
            box = OA(document.createElement('div'), {
                className: 'video-inline-lyrics ha-lyric-skin'
            });
    
            box.setAttribute('data-ha-lyric-skin', '1');
            iv.videoSlot.appendChild(box);
        }
    
        const settings = LyricsEngine.getMainSettings();
    
        // فقط ویدیوی در حال پخش و دارای LRC
        const valid = (
            P.nowPlaying &&
            P.nowPlaying.player === 'video' &&
            item &&
            LyricsEngine.hasLyrics(item) &&
            LyricsEngine.synced &&
            settings.enabled &&
            iv.lyricsVisible !== false
        );
    
        if (!valid) {
            box.classList.add('vis-none');
            box.innerHTML = '';
            LyricsEngine.unmount(box);
            return;
        }
    
        box.classList.remove('vis-none');
    
        // ویدیو همیشه فقط حالت خطی دارد
        LyricsEngine.mount(box, 'sync', 'line');
    
        const media = GetActiveMediaElement();
        LyricsEngine.sync(media ? media.currentTime : 0);
    }

    const LyricsEngine = {
        lines: [],
        activeIndex: -1,
        currentTime: 0,
        offsetMs: 0,
        itemId: null,
        itemType: null,
        lang: 'fa',
        synced: false,
        displayMode: 'normal', // normal | line | focus | card
        _mounts: [], // { el, mode: 'sync'|'static' }
        _lineFadeToken: 0,
        
        getMainSettings() {
            const enabled = GetSetting('playerShowLyrics');
        
            const P = ensurePlayer();
            const isVideo = !!(
                P.nowPlaying &&
                P.nowPlaying.player === 'video'
            );
        
            return {
                enabled: enabled !== false &&
                         enabled !== 0 &&
                         enabled !== '0',
        
                view: isVideo
                    ? 'line'
                    : (GetSetting('lyricDisplayMode') || 'focus'),
        
                lang: GetSetting('lyricLang') || 'fa',
                fontSize: getLyricFontPx(),
                fontFamily: GetSetting('lyricFontFamily') || ''
            };
        },

        getDisplayMode() {
            return this.getMainSettings().view;
        },

        setDisplayMode(mode) {
            this.displayMode = mode || 'normal';
            try { SetSetting('lyricDisplayMode', this.displayMode); } catch (e) {}
            this.activeIndex = -1; // اجبار به رفرش خط فعال بعد از تعویض استایل
            this._rerenderAll();
            try {
                const media = GetActiveMediaElement();
                const t = media ? (media.currentTime || 0) : 0;
                this.sync(t);
            } catch (e) {}
        },

        parseLrc(text) {
            const out = [];
            if (!text) return out;
        
            const rows = String(text || '').split(/\r?\n/);
            const timeRe = /\[(\d{1,2}):(\d{2})(?:[\.:](\d{1,3}))?\]/g;
        
            let inIntro = false;
        
            this.offsetMs = 0;
        
            for (let i = 0; i < rows.length; i++) {
                const line = rows[i].trim();
        
                if (!line) continue;
        
                // Intro block
                if (line.toLowerCase() === '[intro]') {
                    inIntro = true;
                    continue;
                }
        
                if (line.toLowerCase() === '[/intro]') {
                    inIntro = false;
                    continue;
                }
        
                // LRC metadata
                const meta = line.match(/^\[([a-zA-Z]+):(.*)\]$/);
        
                if (meta) {
                    if (meta[1].toLowerCase() === 'offset') {
                        this.offsetMs = parseInt(meta[2], 10) || 0;
                    }
                    continue;
                }
        
                const times = [];
                let match;
                let textStart = 0;
        
                timeRe.lastIndex = 0;
        
                while ((match = timeRe.exec(line)) !== null) {
                    textStart = timeRe.lastIndex;
        
                    let fraction = 0;
        
                    if (match[3]) {
                        if (match[3].length === 1) {
                            fraction = parseInt(match[3], 10) / 10;
                        } else if (match[3].length === 2) {
                            fraction = parseInt(match[3], 10) / 100;
                        } else {
                            fraction = parseInt(match[3], 10) / 1000;
                        }
                    }
        
                    times.push(
                        (parseInt(match[1], 10) * 60) +
                        parseInt(match[2], 10) +
                        fraction
                    );
                }
        
                const lyricText = line.substring(textStart).trim();
        
                if (!lyricText) continue;
        
                // Keep untimed lines in their original position.
                if (!times.length) {
                    out.push({
                        t: -1,
                        text: lyricText,
                        intro: inIntro
                    });
                    continue;
                }
        
                // A line may contain multiple timestamps.
                for (let j = 0; j < times.length; j++) {
                    out.push({
                        t: times[j],
                        text: lyricText,
                        intro: inIntro
                    });
                }
            }
        
            // Do not sort: preserve the original display order.
            return out;
        },

        hasTimedLines(lines) {
            if (!lines || !lines.length) return false;
        
            return lines.some((line) => {
                return line && Number(line.t) >= 0;
            });
        },

        parsePlain(text) {
            return String(text || '')
                .split(/\r?\n/)
                .map((s) => s.trim())
                .filter(Boolean)
                .map((txt) => ({ t: -1, text: txt }));
        },

        /** انتخاب بهترین lyrics entry از item */
        pickEntry(item, preferredLng) {
            if (!item) return null;
            const arr = Array.isArray(item.lyrics) ? item.lyrics : [];
            if (!arr.length) return null;
            let pref = preferredLng;
            if (pref == null || pref === '') {
                try { pref = GetSetting('lyricLang') || ''; } catch (e) { pref = ''; }
            }
            if (!pref) pref = this.lang || 'fa';
            const lng = String(pref).toLowerCase();
            let hit = arr.find((x) => x && x.body && String(x.lng || '').toLowerCase() === lng);
            if (!hit) hit = arr.find((x) => x && x.body && String(x.lng || '').toLowerCase().startsWith(lng.split('-')[0]));
            if (!hit) hit = arr.find((x) => x && x.body);
            return hit || null;
        },

        hasLyrics(item) {
            return !!this.pickEntry(item);
        },
        
        isLrcSource(source) {
            return /(?:^|\r?\n)\s*\[\d{1,2}:\d{2}(?:[\.:]\d{1,3})?\]/
                .test(String(source || ''));
        },
        
        isLrcEntry(entry) {
            if (!entry || !entry.body) return false;
        
            const kind = String(entry.knd || '').toLowerCase();
            const format = String(entry.fmt || '').toLowerCase();
        
            return (
                kind === 'lrc' ||
                format === 'lrc' ||
                this.isLrcSource(entry.body)
            );
        },

        /** اسنپ‌شات لیریک برای bind به یک آیتم صفحه (مستقل از پلیر) */
        _snapshotFromItem(item, preferredLng) {
            if (!item) return null;
            const entry = this.pickEntry(item, preferredLng);
            const snap = {
                itemId: item.id != null ? item.id : null,
                lines: [],
                synced: false,
                offsetMs: 0,
                lang: null
            };
            if (!entry || !entry.body) return snap;
            const body = entry.body;
            if (this.isLrcEntry(entry)) {
                // parseLrc از this.offsetMs هم می‌نویسد — موقتاً جدا نگه می‌داریم
                const prevOff = this.offsetMs;
                this.offsetMs = 0;
                snap.lines = this.parseLrc(body);
                snap.offsetMs = this.offsetMs || 0;
                this.offsetMs = prevOff;
                snap.synced = this.hasTimedLines(snap.lines);
            } else {
                snap.lines = this.parsePlain(body);
                snap.synced = false;
            }
            if (entry.lng) snap.lang = entry.lng;
            return snap;
        },

        loadFromItem(item, preferredLng) {
            this.lines = [];
            this.activeIndex = -1;
            this.offsetMs = 0;
            this.synced = false;
        
            // بررسی اینکه آیتم جدید همان آهنگ قبلی است یا خیر
            const nextItemType = (item && item.meta && item.meta.type) || null;

            const sameItem = (
                this.itemId != null &&
                item &&
                item.id != null &&
                String(this.itemId) === String(item.id) &&
                String(this.itemType || '') === String(nextItemType || '')
            );
        
            // در تغییر زبان، زمان پخش حفظ شود؛
            // در تغییر آهنگ، زمان از صفر شروع شود.
            if (sameItem) {
                try {
                    const media = GetActiveMediaElement();
                    this.currentTime = media
                        ? (media.currentTime || 0)
                        : this.currentTime;
                } catch (e) {}
            } else {
                this.currentTime = 0;
            }
        
            this.itemId = item && item.id != null
                ? item.id
                : null;
        
            this.itemType = nextItemType;
        
            const entry = this.pickEntry(item, preferredLng);
        
            // اگر متن آهنگ موجود نبود، mountهای پلیر پاک‌سازی شوند.
            if (!entry || !entry.body) {
                this._rerenderPlayerMounts();
                return false;
            }
        
            const body = entry.body;
        
            // تشخیص فرمت متن آهنگ
            if (this.isLrcEntry(entry)) {
                this.lines = this.parseLrc(body);
                this.synced = this.hasTimedLines(this.lines);
            } else {
                this.lines = this.parsePlain(body);
                this.synced = false;
            }
        
            if (entry.lng) {
                this.lang = entry.lng;
            }
        
            // حذف mountهای از بین رفته
            this._mounts = this._mounts.filter((m) => {
                return m.el && m.el.isConnected;
            });
        
            // به‌روزرسانی mountها
            this._mounts.forEach((m) => {
                if (m.bound) {
                    // فقط mountهای متصل به همین آهنگ به‌روزرسانی شوند.
                    if (
                        item &&
                        String(m.bound.itemId) === String(item.id)
                    ) {
                        m.bound = this._snapshotFromItem(
                            item,
                            preferredLng
                        );
        
                        this._renderInto(m);
                    }
        
                    return;
                }
        
                // mountهای عمومی پلیر
                this._renderInto(m);
            });
        
            this._applyActive();
        
            return this.lines.length > 0;
        },
        
        clear() {
            this.lines = [];
            this.activeIndex = -1;
            this.currentTime = 0;
            this.offsetMs = 0;
            this.synced = false;
            this.itemId = null;
            this.itemType = null;
        
            this._rerenderPlayerMounts();
        },

        findIndex(timeSec, sourceLines, offsetMs) {
            const lines = sourceLines || this.lines;
            const offset = offsetMs != null ? offsetMs : this.offsetMs;
        
            if (!lines.length) return -1;
        
            const t = (Number(timeSec) || 0) -
                      (Number(offset) || 0) / 1000;
        
            let answer = -1;
            let latestTime = -1;
        
            for (let i = 0; i < lines.length; i++) {
                const lineTime = Number(lines[i].t);
        
                // Untimed lines must never become active.
                if (!Number.isFinite(lineTime) || lineTime < 0) {
                    continue;
                }
        
                if (
                    lineTime <= t &&
                    lineTime >= latestTime
                ) {
                    latestTime = lineTime;
                    answer = i;
                }
            }
        
            return answer;
        },

        sync(timeSec) {
            this.currentTime = Number(timeSec) || 0;
            if (this.synced) {
                this.activeIndex = this.findIndex(this.currentTime);
            } else {
                this.activeIndex = -1;
            }
            this._applyActive();
        },

        /**
         * ثبت container
         * bindItem: اگر داده شود لیریک همان آیتم قفل می‌شود و با عوض شدن پلیر عوض نمی‌شود
         */
        mount(el, mode, viewOverride, bindItem) {
            if (!el) return;
            const bound = bindItem ? this._snapshotFromItem(bindItem) : null;
            if (bound) {
                mode = bound.synced ? 'sync' : 'static';
            } else if (!mode) {
                mode = this.synced ? 'sync' : 'static';
            }
            const view = (viewOverride != null && viewOverride !== '') ? viewOverride : null;
            const exists = this._mounts.find((m) => m.el === el);
            if (exists) {
                exists.mode = mode;
                exists.view = view;
                if (bindItem) exists.bound = bound;
                else if (bound === null && bindItem === null) {
                    /* keep existing bound if any */
                }
            } else {
                this._mounts.push({ el, mode, view, bound: bound || null });
            }
            const m = this._mounts.find((x) => x.el === el);
            this._renderInto(m);
            this._applyActive();
        },

        unmount(el) {
            this._mounts = this._mounts.filter((m) => m.el !== el);
        },

        /** فقط stage پلیر — باکس‌های صفحه سانگ اینجا mount نمی‌شوند */
        mountDefaults(item) {
            if (item) this.loadFromItem(item);
            const stage = document.getElementById('media-stage-lyric');
            if (stage) this.mount(stage, this.synced ? 'sync' : 'static', null);
            const btn = document.getElementById('lyric');
            if (btn) {
                if (this.lines.length) btn.classList.remove('vis-none');
                else btn.classList.add('vis-none');
            }
        },

        _rerenderPlayerMounts() {
            this._mounts = this._mounts.filter((m) => m.el && m.el.isConnected);
            this._mounts.forEach((m) => {
                if (m.bound) return;
                this._renderInto(m);
            });
            this._applyActive();
        },

        _rerenderAll() {
            this._mounts = this._mounts.filter((m) => m.el && m.el.isConnected);
            this._mounts.forEach((m) => this._renderInto(m));
            this._applyActive();
        },

        _viewFor(m) {
            const mode = m.mode;
            const viewOverride = m.view;
            const synced = m.bound ? !!m.bound.synced : this.synced;
            if (mode === 'static' || !synced) return 'static';
            if (viewOverride) return viewOverride;
            return this.getDisplayMode();
        },

        _linesOf(m) {
            const source = (m && m.bound && Array.isArray(m.bound.lines))
                ? m.bound.lines
                : this.lines;
        
            // Player displays all lines; other mounts hide intro lines.
            if (!m || !m.bound) return source;
        
            return source.filter((line) => !line.intro);
        },
        
        _activeIndexOf(m, lines) {
            if (m && m.bound) {
                // Only sync a bound lyric when its item is playing.
                if (
                    this.itemId == null ||
                    String(m.bound.itemId) !== String(this.itemId) ||
                    !m.bound.synced
                ) {
                    return -1;
                }
        
                // Bound mounts use their own lines and offset.
                return this.findIndex(
                    this.currentTime,
                    lines,
                    m.bound.offsetMs
                );
            }
        
            return this.activeIndex;
        },

        _renderInto(m) {
            if (!m || !m.el) return;
            const el = m.el;
            const lines = this._linesOf(m);
            const synced = m.bound ? !!m.bound.synced : this.synced;
            el.innerHTML = '';
            if (!lines.length) {
                el.append(OA(document.createElement('div'), {
                    className: 'ha-lrc-empty',
                    innerHTML: 'No lyrics'
                }));
                return;
            }
            const view = this._viewFor(m);
            if (view === 'line' || view === 'card') {
                const wrap = OA(document.createElement('div'), {
                    className: 'ha-lrc ha-lrc--' + view
                });
                if (view === 'card') {
                    const box = OA(document.createElement('div'), { className: 'ha-lrc-card-box' });
                    const stage = OA(document.createElement('div'), { className: 'ha-lrc-line-stage' });
                    stage.append(OA(document.createElement('div'), {
                        className: 'ha-lrc-fade is-in',
                        innerHTML: ''
                    }));
                    box.append(stage);
                    wrap.append(box);
                } else {
                    const stage = OA(document.createElement('div'), { className: 'ha-lrc-line-stage' });
                    stage.append(OA(document.createElement('div'), {
                        className: 'ha-lrc-fade is-in',
                        innerHTML: ''
                    }));
                    wrap.append(stage);
                }
                el.append(wrap);
                return;
            }
            const wrap = OA(document.createElement('div'), {
                className: 'ha-lrc' + (view === 'focus' ? ' ha-lrc--focus' : '') + (view === 'static' ? ' static' : '')
            });
            const self = this;
            const boundId = m.bound ? m.bound.itemId : null;
            lines.forEach((ln, i) => {
                const row = OA(document.createElement('div'), {className: 'ha-lrc-line'});
                row.textContent = ln.text;
                row.setAttribute('data-i', String(i));
                if (ln.t >= 0) row.setAttribute('data-t', String(ln.t));
                if (synced && ln.t >= 0) {
                    row.addEventListener('click', (ev) => {
                        ev.stopPropagation();
                        // seek فقط اگر این باکس مال ترک در حال پخش باشد
                        if (boundId != null && String(boundId) !== String(self.itemId)) return;
                        const media = GetActiveMediaElement();
                        if (!media || !Number.isFinite(media.duration)) return;
                        try { media.currentTime = Math.max(0, ln.t); } catch (e) {}
                        self.sync(ln.t + 0.01);
                        try { revealPlayerControls(); } catch (e) {}
                    });
                }
                wrap.append(row);
            });
            el.append(wrap);
        },

        _applyActive() {
            this._mounts.forEach((m) => {
                if (!m.el || !m.el.isConnected) return;
                const lines = this._linesOf(m);
                const synced = m.bound ? !!m.bound.synced : this.synced;
                if (m.mode === 'static' || !synced) return;
                const view = this._viewFor(m);
                const idx = this._activeIndexOf(m, lines);

                if (view === 'line' || view === 'card') {
                    const stage = m.el.querySelector('.ha-lrc-line-stage');
                    if (!stage) return;
                    const text = (idx >= 0 && lines[idx]) ? lines[idx].text : '';
                    const cur = stage.querySelector('.ha-lrc-fade.is-in');
                    const curText = cur ? (cur.textContent || '') : '';
                    if (cur && curText === text) return;

                    this._lineFadeToken = (this._lineFadeToken || 0) + 1;
                    const token = this._lineFadeToken;

                    if (cur) {
                        cur.classList.remove('is-in');
                        cur.classList.add('is-out');
                        setTimeout(() => {
                            if (token !== this._lineFadeToken) return;
                            if (cur.parentNode) cur.parentNode.removeChild(cur);
                        }, 360);
                    }
                    const next = OA(document.createElement('div'), {className: 'ha-lrc-fade'});
                    next.textContent = text;
                    stage.append(next);
                    void next.offsetWidth;
                    next.classList.add('is-in');
                    return;
                }

                const rows = m.el.querySelectorAll('.ha-lrc-line');
                let activeEl = null;
                rows.forEach((row, i) => {
                    const isActive = i === idx;
                    const isNear = view === 'focus' && idx >= 0 && (i === idx - 1 || i === idx + 1);
                    row.classList.toggle('active', isActive);
                    row.classList.toggle('past', view === 'normal' && idx >= 0 && i < idx);
                    row.classList.toggle('is-near', isNear);
                    if (isActive) activeEl = row;
                });
                if (activeEl && (view === 'normal' || view === 'focus')) {
                    try {
                        LyricsEngine._scrollLineIntoBox(m.el, activeEl);
                    } catch (e) {}
                }
            });
        },

        /** اسکرول محلی خط فعال داخل container؛ از اسکرول صفحه جلوگیری می‌کند */
        _scrollLineIntoBox(box, lineEl) {
            if (!box || !lineEl) return;
            // مینی‌لیریک / overflow:hidden → اسکرول لازم نیست (فوکوس با show/hide کار می‌کند)
            if (box.classList.contains('mini-lyric') || (box.id === 'mini-lyric')) return;
            if (box.closest && box.closest('.mini-lyric')) return;

            let scroller = null;
            const candidates = [box, box.querySelector('.ha-lrc'), box.querySelector('.max-lyrics-body')];
            for (let i = 0; i < candidates.length; i++) {
                const el = candidates[i];
                if (!el) continue;
                const st = window.getComputedStyle(el);
                const oy = st.overflowY || st.overflow;
                if ((oy === 'auto' || oy === 'scroll') && el.scrollHeight > el.clientHeight + 2) {
                    scroller = el;
                    break;
                }
            }
            if (!scroller) {
                // بالا برو تا یک والد اسکرول‌پذیر داخل mount پیدا شود
                let p = lineEl.parentElement;
                while (p && p !== box.parentElement) {
                    const st = window.getComputedStyle(p);
                    const oy = st.overflowY || st.overflow;
                    if ((oy === 'auto' || oy === 'scroll') && p.scrollHeight > p.clientHeight + 2) {
                        scroller = p;
                        break;
                    }
                    if (p === box) break;
                    p = p.parentElement;
                }
            }
            if (!scroller) return;

            const boxRect = scroller.getBoundingClientRect();
            const lineRect = lineEl.getBoundingClientRect();
            const offset =
                (lineRect.top - boxRect.top) -
                (scroller.clientHeight / 2 - lineEl.offsetHeight / 2) +
                scroller.scrollTop;
            const max = Math.max(0, scroller.scrollHeight - scroller.clientHeight);
            const next = Math.max(0, Math.min(max, offset));
            if (Math.abs(scroller.scrollTop - next) < 2) return;
            try {
                scroller.scrollTo({ top: next, behavior: 'smooth' });
            } catch (e) {
                scroller.scrollTop = next;
            }
        }
    };


    function UpdateAllProgress() {
        const media = GetActiveMediaElement();
        if (!media) return;
        const P = ensurePlayer();
        const current = media.currentTime || 0;
        const duration = media.duration || 0;
        const isLive = !!(P.nowPlaying && P.nowPlaying.type === 'live');
        const durationLabel = isLive ? 'Live' : FormatTime(duration);
        const percent = duration > 0 ? (current / duration) * 100 : 0;
    
        // موقع درگ seekbar مقدار را بازنویسی نکن (مخصوصاً موبایل)
        if (!P._seeking) {
            document.querySelectorAll('.video-inline-seek, .form-range').forEach((el) => {
                if (el === document.activeElement || el._haSeeking) return;
                el.value = percent;
                if (el.max != 100) el.max = 100;
            });
        }
        if (MinSkb && !P._seeking) MinSkb.style.width = percent + '%';
        if (MaxTim && MaxTim.length >= 1) MaxTim[0].innerHTML = FormatTime(current);
        if (MaxTim && MaxTim.length >= 2) MaxTim[1].innerHTML = durationLabel;
        document.querySelectorAll('.video-inline-times .t-cur').forEach((el) => { el.innerHTML = FormatTime(current); });
        document.querySelectorAll('.video-inline-times .t-dur').forEach((el) => { el.textContent = durationLabel; });
        // فقط زمان‌های خود پلیر — نه ستون Length/duration لیست ترک‌ها
        document.querySelectorAll('.current-time').forEach((el) => {
            if (el.closest('.track-line') || el.closest('.meta')) return;
            el.innerHTML = FormatTime(current);
        });
        document.querySelectorAll('.duration').forEach((el) => {
            if (el.closest('.track-line') || el.closest('.meta')) return;
            el.textContent = durationLabel;
        });
        // سینک لیریک با زمان پخش
        try { LyricsEngine.sync(current); } catch (e) {}
    }
    
    function setArtworkEl(container, thumbUrl) {
        if (!container) return;
        // imgهای قبلی را بردار (placeholder بماند)
        const imgs = container.querySelectorAll('img');
        for (let i = 0; i < imgs.length; i++) {
            imgs[i].remove();
        }
        if (thumbUrl) {
            container.append(
                OA(document.createElement('img'), { src: thumbUrl })
            );
        }
    }
    
    /** تامب انر سورس در حال پخش برای نوار دسکتاپ */
    function resolveNowPlayingOwner(item) {
        if (!item) return null;
        try {
            collectOwnersFromItem(item);
        } catch (e) {}
        const P = ensurePlayer();
        const sources = getPlayableSources(item);
        if (!sources.length) return null;
        let idx = 0;
        if (P.nowPlaying && P.nowPlaying.sourceIndex != null) {
            idx = Number(P.nowPlaying.sourceIndex) || 0;
        }
        if (idx < 0 || idx >= sources.length) idx = 0;
        const src = sources[idx];
        if (!src) return null;
        const oid = sourceOwnerId(src);
        let owner = src.owner && typeof src.owner === 'object' ? src.owner : null;
        if (!owner || !ownerMetaThumbKey(owner)) {
            const fromDb = getOwner(oid);
            if (fromDb) owner = fromDb;
        }
        return owner;
    }

    function updateMaxDeskOwnerThumb(item) {
        const owner = resolveNowPlayingOwner(item);
        const thumbUrl = ownerThumbUrl(ownerMetaThumbKey(owner));
        const alt = (owner && owner.name) || '';

        // نوار دسکتاپ — با placeholder در نبود تصویر
        const deskBox = MaxDeskOwnerThumb || (MaxDeskPly && MaxDeskPly.querySelector('.owner .owner-thumb'));
        if (deskBox) {
            deskBox.innerHTML = '';
            if (thumbUrl) {
                deskBox.append(
                    OA(document.createElement('img'), {
                        src: thumbUrl,
                        alt: alt
                    })
                );
            } else {
                deskBox.append(
                    OA(document.createElement('span'), {
                        className: 'placeholder',
                        innerHTML: typeof svg_dons !== 'undefined' ? svg_dons : ''
                    })
                );
            }
        }

        // فول‌اسکرین (#player-owner) — فقط تصویر؛ بدون placeholder
        const fsBox = document.getElementById('player-owner');
        if (fsBox) {
            fsBox.innerHTML = '';
            if (thumbUrl) {
                fsBox.append(
                    OA(document.createElement('img'), {
                        src: thumbUrl,
                        alt: alt
                    })
                );
            }
        }
    }

    function UpdateNowPlayingMeta(item) {
        if (!item) return;
    
        const name = item.name || '';
        let artistName = '';
        if (item.artists && item.artists[0]) {
            const aid =
                typeof item.artists[0] === 'object'
                    ? item.artists[0].id
                    : item.artists[0];
            if (SN.artist && SN.artist[aid]) {
                artistName = SN.artist[aid].name || '';
            }
        }
    
        // artwork پلیر (مربعی/چرخش): tmb → tmv → cvr
        const srcThumb = resolvePlayerArtThumbUrl(item);
    
        setArtworkEl(MinArt, srcThumb);
        setArtworkEl(MaxArt, srcThumb);
        setArtworkEl(MaxDeskArt, srcThumb);
    
        if (MinTx1) MinTx1.innerHTML = name;

        // Mini Player: Live subtitle shows the channel owner, not an artist.
        let miniSubtitle = artistName;
        const nowPlaying = ensurePlayer().nowPlaying;
        if (nowPlaying && nowPlaying.type === 'live') {
            const liveOwner = item.owner && typeof item.owner === 'object' ? item.owner : null;
            let ownerName = liveOwner && liveOwner.name ? String(liveOwner.name).trim() : '';
            const ownerId = liveOwner && liveOwner.id != null ? Number(liveOwner.id) : null;

            if (!ownerName && ownerId != null && ownerId !== 0) {
                const cachedOwner = getOwner(ownerId);
                ownerName = cachedOwner && cachedOwner.name ? String(cachedOwner.name).trim() : '';
            }

            miniSubtitle = ownerId === 0 || /^hamrahang$/i.test(ownerName) ? '' : ownerName;
        }

        if (MinTx2) MinTx2.innerHTML = miniSubtitle;
        if (MaxTx1) MaxTx1.innerHTML = name;
        if (MaxTx2) {
            const small = MaxTx2.querySelector('small');
            if (small) small.innerHTML = artistName;
            else MaxTx2.innerHTML = artistName;
        }
        if (MaxDeskTx1) MaxDeskTx1.innerHTML = name;
        if (MaxDeskTx2) MaxDeskTx2.innerHTML = artistName;

        // تامب انر سورس فعلی (ha_owner / sources[].owner)
        try {
            updateMaxDeskOwnerThumb(item);
        } catch (e) {}
        
        document.querySelectorAll('.plays-count').forEach((i) => {
            i.innerHTML = item.meta && item.meta.ncp != null
                ? item.meta.ncp
                : '';
        });
    
        // media-stage: تامب + عنوان + CRAL هنرمندان + CRAB about + پس‌زمینه
        const stageThumb = document.getElementById('media-stage-thumb');
        if (stageThumb) {
            if (srcThumb) {
                stageThumb.src = srcThumb;
                stageThumb.classList.remove('vis-none');
            } else {
                stageThumb.removeAttribute('src');
                stageThumb.classList.add('vis-none');
            }
        }
        const stageTitle = document.getElementById('media-stage-title');
        if (stageTitle){ 
            stageTitle.innerHTML = name;
            stageTitle.setAttribute('data-content',name);                 
        }

        const stageArtists = document.getElementById('media-stage-artists');
        if (stageArtists) {
            stageArtists.innerHTML = '';
            if (item.artists && item.artists.length) {
                stageArtists.append(CRAL(item.artists));
            }
        }

        const stageAbout = document.getElementById('media-stage-about');
        if (stageAbout) {
            stageAbout.innerHTML = '';
            if (item.meta && (item.meta.des || item.meta.rls || item.meta.ncp != null || item.meta.dur != null || item.meta.bd)) {
                stageAbout.append(CRAB(item.meta));
            }
        }

        const stageBg = document.getElementById('stage-bg');
        if (stageBg) {
            const bgUrl = resolveMediaStageBgUrl(item);
            if (bgUrl) {
                stageBg.style.backgroundImage = 'url(' + bgUrl + ')';
            } else {
                stageBg.style.backgroundImage = '';
            }
        }
    
        // لیریک برای stage + اهداف ثبت‌شده + mini-lyric
        try {
            LyricsEngine.mountDefaults(item);
            CRML(item);
            applyPlayerLyricsVisibility();
            syncInlineVideoLyrics(item);
            const stageLyr = document.getElementById('media-stage-lyric');
            if (stageLyr && LyricsEngine.lines.length) {
                // پیش‌فرض مخفی نباشد اگر کاربر قبلاً باز کرده
                if (typeof stageLyr.dataset.open === 'undefined') {
                    stageLyr.classList.remove('is-hidden');
                    stageLyr.dataset.open = '1';
                }
            }
        } catch (e) {}

        showPlayerChrome();
    }
    
    function applyPlayerMode(kind) {
        if (!Player) return;
    
        const stage = document.getElementById('media-stage');
    
        if (kind === 'video') {
            if (Video) Video.classList.remove('vis-none');
            if (stage) stage.classList.add('vis-none');
        } else {
            if (Video) {
                Video.pause();
                if (Video.parentNode === Player) Video.classList.add('vis-none');
            }
    
            if (stage) stage.classList.remove('vis-none');
        }
    }
    
    function sourceBit(s) {
        if (!s) return 0;
        if (typeof s.bit === 'number') return s.bit;
        if (typeof s.bit === 'string') return parseInt(s.bit, 10) || 0;
        return 0;
    }

    /** دمو فقط در دانلود؛ برای پلیر حذف می‌شود */
    function isDemoSource(s) {
        return !!(s && String(s.type || '').toLowerCase() === 'demo');
    }

    /** سورس‌های قابل پخش (بدون demo، با url) */
    function getPlayableSources(item) {
        if (!item || !Array.isArray(item.sources)) return [];
        return item.sources.filter((s) => s && s.url && !isDemoSource(s));
    }

    /**
     * برند دامنه از URL — مثلاً s1.cdnmrtehran.ir → cdnmrtehran
     * برای owner بی‌نام / id=0 در لیست دانلود
     */
    function hostLabelFromUrl(url) {
        try {
            let h = new URL(String(url)).hostname.toLowerCase().replace(/^www\./, '');
            const parts = h.split('.').filter(Boolean);
            if (!parts.length) return '';
            let i = 0;
            if (parts.length >= 3 && /^(s\d+|dl|cdn|static|media|mp3|video|m|files?)$/i.test(parts[0])) {
                i = 1;
            }
            if (parts.length - i >= 2) {
                return parts[parts.length - 2];
            }
            return parts[i] || parts[0];
        } catch (e) {
            return '';
        }
    }
    
    function pickSourceByQuality(sources, qualityPref) {
        if (!Array.isArray(sources) || !sources.length) return 0;
        const pref = qualityPref || 'medium';
        const indexed = sources.map((s, i) => ({ i, bit: sourceBit(s) }));
        const anyBit = indexed.some((x) => x.bit > 0);
        if (!anyBit) {
            if (pref === 'high') return 0;
            if (pref === 'low') return sources.length - 1;
            return Math.floor((sources.length - 1) / 2);
        }
        indexed.sort((a, b) => a.bit - b.bit);
        if (pref === 'low') return indexed[0].i;
        if (pref === 'high') return indexed[indexed.length - 1].i;
        const target = (indexed[0].bit + indexed[indexed.length - 1].bit) / 2;
        let best = indexed[0];
        let bestDiff = Math.abs(best.bit - target);
        for (let k = 1; k < indexed.length; k++) {
            const d = Math.abs(indexed[k].bit - target);
            if (d < bestDiff) { best = indexed[k]; bestDiff = d; }
        }
        return best.i;
    }

    /**
     * @param {number} index
     * @param {{ preserveTime?: boolean }} [options]
     * preserveTime=true → بعد از تعویض سورس همان ثانیه ادامه می‌دهد
     */
    function PlayMediaSourceAt(index, options) {
        const P = ensurePlayer();
        if (!P.nowPlaying) return;
        options = options || {};
    
        const sources = getPlayableSources(P.nowPlaying.item);
        const media = GetActiveMediaElement();
        if (!media) return;
    
        if (!sources.length || index < 0 || index >= sources.length) {
            console.warn('[HA][PlayMediaSourceAt] no valid source', { index, sourcesLen: sources.length });
            HandleAllSourcesFailed();
            return;
        }
    
        const src = sources[index];
        const gen = P.playGen;
        const nowPlaying = P.nowPlaying;
        cancelSourceStallWatch();
        
        const bit = sourceBit(src);
        const srcName = src.name || src.label || src.title || (src.id != null ? ('id:' + src.id) : '');
        
        // شناسه مستقل برای هر بار تلاش پخش یک سورس
        P._sourceAttemptSeq = (P._sourceAttemptSeq || 0) + 1;
        
        const attemptId = P._sourceAttemptSeq;
        nowPlaying._sourceAttemptId = attemptId;
    
        // تایم فعلی را قبل از عوض شدن src بگیر
        let resumeTime = 0;
        if (options.preserveTime) {
            const t = Number(media.currentTime);
            if (Number.isFinite(t) && t > 0.25) resumeTime = t;
        }
        const wantPlay = options.autoplay !== false; // پیش‌فرض: بعد از لود پخش شود
    
        setPlayerWaiting(true);
    
        P.nowPlaying.sourceIndex = index;
        P.nowPlaying.currentSource = src;
        P.nowPlaying.currentBit = bit;
        P.nowPlaying.currentUrl = src.url || '';
        P.nowPlaying._sourceFailed = false;
        P.nowPlaying.isBuffering = true;
        P.nowPlaying.isPlaying = false;
        P.nowPlaying._resumeTime = resumeTime;
        try {
            if (P.nowPlaying.item) updateMaxDeskOwnerThumb(P.nowPlaying.item);
        } catch (e) {}
        
        // حذف Listener خطای تلاش قبلی روی همین عنصر مدیا
        if (media._haSourceErrorHandler) {
            media.removeEventListener(
                'error',
                media._haSourceErrorHandler
            );
        
            media._haSourceErrorHandler = null;
        }
        
        // Listener اختصاصی همین سورس و همین تلاش پخش
        const onSourceError = () => {
        
            const currentP = ensurePlayer();
            const currentNP = currentP.nowPlaying;
        
            // اگر عنصر مدیا، آهنگ، نسل پخش یا تلاش سورس عوض شده،
            // این خطا متعلق به وضعیت فعلی نیست.
            if (
                GetActiveMediaElement() !== media ||
                currentP.playGen !== gen ||
                currentNP !== nowPlaying ||
                currentNP._sourceAttemptId !== attemptId ||
                currentNP.sourceIndex !== index
            ) {
                console.log('[HA][source:error] stale error ignored', {
                    sourceIndex: index,
                    attemptId: attemptId,
                    currentAttemptId: currentNP
                        ? currentNP._sourceAttemptId
                        : null,
                    gen: gen,
                    currentGen: currentP.playGen
                });
        
                return;
            }
        
            const mediaErr = media.error;
        
            console.warn('[HA][source:error]', {
                sourceIndex: index,
                attemptId: attemptId,
                bit: bit,
                name: srcName || null,
                url: String(src.url || '').slice(0, 80),
                mediaErrorCode: mediaErr ? mediaErr.code : null,
                mediaErrorMessage: mediaErr ? mediaErr.message : null,
                id: nowPlaying.id,
                type: nowPlaying.type,
                gen: gen
            });
        
            setPlayerWaiting(true);
            nowPlaying.isBuffering = true;
        
            UpdateAllPlayButtons();
            setArtSpinning(false);
        
            handleSourceFailure(index);
        };
        
        media._haSourceErrorHandler = onSourceError;
        media.addEventListener('error', onSourceError);
    
        UpdateAllPlayButtons();
    
        console.log('[HA][PlayMediaSourceAt]', {
            sourceIndex: index,
            bit: bit,
            name: srcName || null,
            url: (src.url || '').slice(0, 80),
            resumeTime: resumeTime,
            preserveTime: !!options.preserveTime,
            gen: gen,
            id: P.nowPlaying.id,
            type: P.nowPlaying.type
        });
    
        if (!src.url) {
            console.warn('[HA][PlayMediaSourceAt] empty url → failure', { sourceIndex: index, bit, name: srcName });
            handleSourceFailure(index);
            return;
        }
    
        // listener یک‌بار برای seek بعد از metadata
        const onMeta = () => {
            media.removeEventListener('loadedmetadata', onMeta);
        
            const currentP = ensurePlayer();
            const currentNP = currentP.nowPlaying;
        
            if (
                currentP.playGen !== gen ||
                currentNP !== nowPlaying ||
                currentNP._sourceAttemptId !== attemptId ||
                currentNP.sourceIndex !== index
            ) {
                console.log('[HA][loadedmetadata] stale event ignored', {
                    gen: gen,
                    currentGen: currentP.playGen,
                    attemptId: attemptId
                });
        
                return;
            }
        
            const rt = nowPlaying._resumeTime;
        
            if (
                rt > 0 &&
                Number.isFinite(media.duration) &&
                media.duration > 0
            ) {
                const target = Math.min(
                    rt,
                    Math.max(0, media.duration - 0.35)
                );
        
                try {
                    media.currentTime = target;
        
                    console.log(
                        '[HA][PlayMediaSourceAt] resumed at',
                        target
                    );
        
                } catch (e) {
                    console.warn(
                        '[HA][PlayMediaSourceAt] resume seek failed',
                        e
                    );
                }
            }
        
            nowPlaying._resumeTime = 0;
        };
        media.addEventListener('loadedmetadata', onMeta);
    
        try { media.pause(); } catch (e) {}
        media.src = src.url;
        if (media.readyState >= 1) {
            try { onMeta(); } catch (e) {}
        }
    
        if (!wantPlay) return;
        const p = media.play();
        if (p !== undefined) {
            p.catch((err) => {
        
                const currentP = ensurePlayer();
                const currentNP = currentP.nowPlaying;
        
                if (
                    currentP.playGen !== gen ||
                    currentNP !== nowPlaying ||
                    currentNP._sourceAttemptId !== attemptId ||
                    currentNP.sourceIndex !== index
                ) {
                    console.log('[HA][play().catch] stale attempt ignored', {
                        sourceIndex: index,
                        attemptId: attemptId,
                        currentAttemptId: currentNP
                            ? currentNP._sourceAttemptId
                            : null,
                        gen: gen,
                        currentGen: currentP.playGen
                    });
        
                    return;
                }
                // AbortError / NotAllowedError را به عنوان شکست سورس حساب نکن
                const name = err && err.name ? err.name : '';
                if (name === 'AbortError' || name === 'NotAllowedError') {
                    console.log('[HA][play().catch] ignored', { name, sourceIndex: index, gen, currentGen: P.playGen });
                    return;
                }
                if (gen !== P.playGen) {
                    console.log('[HA][play().catch] stale gen, ignore', { gen, current: P.playGen, sourceIndex: index });
                    return;
                }
                console.warn('[HA][play().catch] real error → source failure', {
                    errName: name,
                    message: err && err.message,
                    sourceIndex: index,
                    bit: bit,
                    name: srcName || null,
                    gen: gen
                });
                handleSourceFailure(index);
            });
        }
    }

    function PlayPreferredSource() {
        const P = ensurePlayer();
        if (!P.nowPlaying || !P.nowPlaying.item) return;
    
        const sources = getPlayableSources(P.nowPlaying.item);
        if (!sources.length) {
            HandleAllSourcesFailed();
            return;
        }
    
        const pref =
            P.nowPlaying.player === 'video'
                ? (GetSetting('videoQuality') || 'medium')
                : (GetSetting('audioQuality') || 'medium');
    
        PlayMediaSourceAt(pickSourceByQuality(sources, pref));
    }
    
    function handleSourceFailure(failedIndex) {
        const P = ensurePlayer();
        if (!P.nowPlaying) return;
    
        // جلوگیری از double-fire روی همان ایندکس
        if (P.nowPlaying.sourceIndex !== failedIndex || P.nowPlaying._sourceFailed) {
            console.log('[HA][handleSourceFailure] skip double', {
                failedIndex,
                currentIndex: P.nowPlaying.sourceIndex,
                alreadyFailed: !!P.nowPlaying._sourceFailed
            });
            return;
        }
        P.nowPlaying._sourceFailed = true;
        cancelSourceStallWatch();
    
        const sources = getPlayableSources(P.nowPlaying.item);
        const failedSrc = sources[failedIndex] || null;
        const bit = failedSrc ? sourceBit(failedSrc) : (P.nowPlaying.currentBit || 0);
        const srcName = failedSrc
            ? (failedSrc.name || failedSrc.label || failedSrc.title || (failedSrc.id != null ? ('id:' + failedSrc.id) : ''))
            : '';
    
        // ثبت سورس‌های امتحان‌شده تا بتوانیم به سورس‌های قبلی هم برگردیم
        if (!P.nowPlaying._triedSources) P.nowPlaying._triedSources = {};
        P.nowPlaying._triedSources[failedIndex] = true;
    
        console.warn('[HA][handleSourceFailure]', {
            sourceIndex: failedIndex,
            bit: bit,
            name: srcName || null,
            url: failedSrc && failedSrc.url ? String(failedSrc.url).slice(0, 80) : (P.nowPlaying.currentUrl || '').slice(0, 80),
            totalSources: sources.length,
            tried: Object.keys(P.nowPlaying._triedSources).map(Number),
            id: P.nowPlaying.id,
            type: P.nowPlaying.type,
            gen: P.playGen
        });
    
        // اول از failed+1 به بعد، بعد از 0 تا failed (سورس‌های قبلی هم امتحان می‌شوند)
        let next = -1;
        for (let i = failedIndex + 1; i < sources.length; i++) {
            if (!P.nowPlaying._triedSources[i]) { next = i; break; }
        }
        if (next < 0) {
            for (let i = 0; i < failedIndex; i++) {
                if (!P.nowPlaying._triedSources[i]) { next = i; break; }
            }
        }
    
        if (next >= 0) {
            console.log('[HA][handleSourceFailure] try another source', { nextIndex: next, total: sources.length });
            // _sourceFailed را برای ایندکس جدید آزاد می‌کنیم تا بتوان fail بعدی را هم ثبت کرد
            P.nowPlaying._sourceFailed = false;
            PlayMediaSourceAt(next, { preserveTime: true });
            return;
        }
    
        console.warn('[HA][handleSourceFailure] all sources failed → HandleAllSourcesFailed');
        HandleAllSourcesFailed();
    }
    
    function HandleAllSourcesFailed() {
        const P = ensurePlayer();
        if (!P.nowPlaying) return;
    
        console.warn('[HA][HandleAllSourcesFailed]', {
            id: P.nowPlaying.id,
            type: P.nowPlaying.type,
            lastSourceIndex: P.nowPlaying.sourceIndex,
            skipAttempts: (P.skipAttempts || 0) + 1,
            queueLen: (P.queue || []).length,
            gen: P.playGen
        });
    
        setPlayerWaiting(false);
        P.nowPlaying.isPlaying = false;
        P.nowPlaying.isBuffering = false;
        UpdateAllPlayButtons();
    
        P.skipAttempts = (P.skipAttempts || 0) + 1;
        const max = P.queue.length || 1;
        if (P.skipAttempts >= max) {
            P.skipAttempts = 0;
            console.warn('[HA][HandleAllSourcesFailed] max skipAttempts reached, stop');
            return;
        }
        PlayNext(true);
    }
    
    async function playQueueAt(index) {
        const P = ensurePlayer();
        if (!P.queue.length || index < 0 || index >= P.queue.length) return;
        const row = P.queue[index];
        const gen = ++P.playGen;
        P.queueIndex = index;
        setPlayerWaiting(true);
        console.log('[HA][playQueueAt] start', {
            index,
            id: row.id,
            type: row.type,
            gen
        });
    
        const item = await ensureQueueItemLoaded(row);
        if (gen !== P.playGen) {
            console.log('[HA][playQueueAt] stale after load, abort', { gen, current: P.playGen });
            return;
        }
        if (!item) {
            console.warn('[HA][playQueueAt] no item', row);
        
            setPlayerWaiting(false);
        
            P.skipAttempts = (P.skipAttempts || 0) + 1;
        
            if (P.skipAttempts >= P.queue.length) {
                P.skipAttempts = 0;
        
                console.warn(
                    '[HA][playQueueAt] all queue items failed to load'
                );
        
                UpdateAllPlayButtons();
                return;
            }
        
            PlayNext(true);
            return;
        }
        
        const kind = playerKind(row.type, item);
        // سوییچ مدیا: pause + clear src روی عنصر غیرفعال
        if (kind === 'video') {
            if (Audio) {
                try { Audio.pause(); } catch (e) {}
                try { Audio.removeAttribute('src'); Audio.load(); } catch (e) {}
            }
        } else {
            if (Video) {
                try { Video.pause(); } catch (e) {}
                try { Video.removeAttribute('src'); Video.load(); } catch (e) {}
            }
        }
    
        P._lastHistoryKey = null;
        P.nowPlaying = {
            id: row.id,
            type: row.type,
            player: kind,
            item: item,
            index: index,
            isPlaying: false,   // تا event play/playing
            isBuffering: true,
            sourceIndex: 0,
            playGen: gen
        };
    
        applyPlayerMode(kind);
        UpdateNowPlayingMeta(item);
        CRQT();
        UpdateAllPlayButtons();   // اینجا wlap می‌آید چون waiting=true
        if (gen !== P.playGen) {
            console.log('[HA][playQueueAt] stale before PlayPreferredSource', { gen, current: P.playGen });
            return;
        }
        PlayPreferredSource();    // داخلش src + play؛ waiting با event playing خاموش می‌شود
    }

    function isNowPlayingId(id, playerKind) {
        const P = ensurePlayer();
        const np = P.nowPlaying;
        if (!np) return false;
        if (Number(np.id) !== Number(id)) return false;
        if (playerKind && np.player !== playerKind) return false;
        return true;
    }
    
    function TogglePlayPause() {
        const P = ensurePlayer();
        if (!P.nowPlaying) return;
        const media = GetActiveMediaElement();
        if (!media) return;
        if (!media.paused) {
            cancelSourceStallWatch();
            setPlayerWaiting(false);
            P.nowPlaying.isBuffering = false;
            P.nowPlaying.isSeeking = false;
            media.pause();
            UpdateAllPlayButtons();
            setArtSpinning(false);
            return;
        }
        if (P.waiting) return;
        const hasSrc = !!(media.currentSrc || media.getAttribute('src'));
        if (!hasSrc) {
            PlayMediaSourceAt(P.nowPlaying.sourceIndex || 0);
            return;
        }
        const gen = P.playGen;
        const p = media.play();
        if (p !== undefined) {
            p.catch((err) => {
                const name = err && err.name ? err.name : '';
                if (name === 'AbortError' || name === 'NotAllowedError') {
                    console.log('[HA][TogglePlayPause play().catch] ignored', { name, gen });
                    return;
                }
                if (gen !== P.playGen) return;
                console.warn('[HA][TogglePlayPause play().catch]', { name, message: err && err.message, gen });
            });
        }
    }
    
    function getNextQueueIndex(fromError) {
        const P = ensurePlayer();
        const q = P.queue || [];
        if (!q.length) return -1;
        const cur = typeof P.queueIndex === 'number' ? P.queueIndex : 0;
        const mode = P.repeat || 'off';
        const shuffle = !!P.shuffle;
    
        if (!shuffle) {
            let next = cur + 1;
            if (next >= q.length) return mode === 'all' ? 0 : -1;
            return next;
        }

        /* ادامه تاریخچه پس از برگشت با Previous */
        const history = P.shuffleHistory || [];
        const historyNext = P.shuffleHistoryIndex + 1;
        if (historyNext >= 0 && historyNext < history.length) {
            const nextKey = history[historyNext];
            const historyIndex = q.findIndex((row) => queueItemKey(row) === nextKey);
            if (historyIndex >= 0) return historyIndex;
        }
        
        let remaining = [];
        for (let i = 0; i < q.length; i++) {
            if (i === cur && !fromError) continue;
            if (!P.playedInShuffle[queueItemKey(q[i])]) remaining.push(i);
        }
        if (!remaining.length) {
            if (mode === 'all') {
                resetShuffleMemory();
                remaining = [];
                for (let i = 0; i < q.length; i++) {
                    if (i !== cur) remaining.push(i);
                }
                if (!remaining.length) return cur;
            } else return -1;
        }
        return remaining[Math.floor(Math.random() * remaining.length)];
    }
    
    function PlayNext(fromError) {
        const P = ensurePlayer();
        if (!P.queue.length || (!P.nowPlaying && !fromError)) {return;}
        if (!fromError && P.repeat === 'one') {
            const media = GetActiveMediaElement();
            if (media) {
                media.currentTime = 0;
                const p = media.play();
                if (p) p.catch(() => {});
            }
            return;
        }
        const next = getNextQueueIndex(!!fromError);
        if (next < 0) {
            if (P.nowPlaying) {
                P.nowPlaying.isPlaying = false;
                P.nowPlaying.isBuffering = false;
            }
        
            setPlayerWaiting(false);
            UpdateAllPlayButtons();
            return;
        }
        playQueueAt(next);
    }
    
    function getPrevQueueIndex() {
        const P = ensurePlayer();
        const q = P.queue || [];
        if (!q.length) return -1;
        const cur = typeof P.queueIndex === 'number' ? P.queueIndex : 0;
        const mode = P.repeat || 'off';
        const shuffle = !!P.shuffle;
    
        if (!shuffle) {
            let prev = cur - 1;
            if (prev < 0) return mode === 'all' ? q.length - 1 : -1;
            return prev;
        }
    
        // Shuffle: برگشت به آیتم قبلی در تاریخچه واقعی پخش
        const history = P.shuffleHistory || [];
        const historyCurrent = P.shuffleHistoryIndex;
        const currentRow = q[cur];
        const currentKey = currentRow ? queueItemKey(currentRow) : '';
        
        /* اگر آیتم فعلی هنوز وارد تاریخچه نشده، آخرین آیتم پخش‌شده قبلی است */
        if (
            historyCurrent >= 0 &&
            historyCurrent < history.length &&
            history[historyCurrent] !== currentKey
        ) {
            const pendingPrevKey = history[historyCurrent];
            const pendingPrevIndex = q.findIndex(
                (row) => queueItemKey(row) === pendingPrevKey
            );
        
            if (pendingPrevIndex >= 0) return pendingPrevIndex;
        }
        
        const historyPrev = historyCurrent - 1;
        if (historyPrev >= 0 && historyPrev < history.length) {
            const prevKey = history[historyPrev];
            const prevIndex = q.findIndex((row) => queueItemKey(row) === prevKey);
            if (prevIndex >= 0) return prevIndex;
        }
        // هنوز چیزی پخش نشده → مثل حالت عادی به قبلی برو
        let prev = cur - 1;
        if (prev < 0) return mode === 'all' ? q.length - 1 : -1;
        return prev;
    }
    
    function PlayPrevious() {
        const P = ensurePlayer();
        if (!P.nowPlaying) return;
    
        const media = GetActiveMediaElement();
    
        /* هنوز اطلاعات آهنگ انتخاب‌شده بارگذاری نشده است */
        const isPendingLoad = !!(
            P.waiting &&
            P.nowPlaying.playGen !== P.playGen
        );
    
        if (!isPendingLoad && P.nowPlaying.type !== 'live' && media && media.currentTime > 3) {
            media.currentTime = 0;
            const p = media.play();
            if (p) p.catch(() => {});
            return;
        }
    
        const prev = getPrevQueueIndex();
    
        if (prev < 0) {
            console.log('[HA][PlayPrevious] no previous', {
                queueIndex: P.queueIndex,
                repeat: P.repeat,
                shuffle: P.shuffle
            });
            return;
        }
    
        console.log('[HA][PlayPrevious]', {
            from: P.queueIndex,
            to: prev,
            shuffle: !!P.shuffle,
            repeat: P.repeat
        });
    
        playQueueAt(prev);
    }

    function cycleRepeatMode() {
        const P = ensurePlayer();
        const order = ['off', 'one', 'all'];
        P.repeat = order[(order.indexOf(P.repeat || 'off') + 1) % 3];
        UpdateRepeatShuffleUI();
        return P.repeat;
    }
    
    function toggleShuffle() {
        const P = ensurePlayer();
        P.shuffle = !P.shuffle;
        resetShuffleMemory();
        if (P.shuffle && P.nowPlaying && P.nowPlaying.isPlaying) {markPlayed(P.nowPlaying);}
        UpdateRepeatShuffleUI();
        return P.shuffle;
    }
    
    function UpdateRepeatShuffleUI() {
        const P = ensurePlayer();
        const mode = P.repeat || 'off';   // off | one | all
        const shuffleOn = !!P.shuffle;
    
        const repeatIcon =
            mode === 'one' ? svg_rpt1 :
            mode === 'all' ? svg_rpta :
            svg_rpt;
    
        const shuffleIcon = shuffleOn ? svg_shfx : svg_shfo;
    
        const repeatEls = [];
        if (MaxMobBtn && MaxMobBtn[0]) repeatEls.push(MaxMobBtn[0]);
        if (MaxDeskBtns && MaxDeskBtns[0]) repeatEls.push(MaxDeskBtns[0]);
        document.querySelectorAll('#repeat, .repeat').forEach((el) => {
            if (repeatEls.indexOf(el) === -1) repeatEls.push(el);
        });
    
        repeatEls.forEach((el) => {
            el.innerHTML = repeatIcon;
            el.classList.remove('active', 'repeat-off', 'repeat-one', 'repeat-all');
            el.classList.add('repeat-' + mode);
            if (mode !== 'off') el.classList.add('active');
            el.title =
                mode === 'one' ? 'Repeat one' :
                mode === 'all' ? 'Repeat all' :
                'Repeat off';
        });
    
        const shuffleEls = [];
        if (MaxMobBtn && MaxMobBtn[4]) shuffleEls.push(MaxMobBtn[4]);
        if (MaxDeskBtns && MaxDeskBtns[4]) shuffleEls.push(MaxDeskBtns[4]);
        document.querySelectorAll('#shuffle, .btn-shuffle').forEach((el) => {
            if (shuffleEls.indexOf(el) === -1) shuffleEls.push(el);
        });
    
        shuffleEls.forEach((el) => {
            el.innerHTML = shuffleIcon;
            el.classList.toggle('active', shuffleOn);
            el.classList.toggle('shuffle-on', shuffleOn);
            el.classList.toggle('shuffle-off', !shuffleOn);
            el.title = shuffleOn ? 'Shuffle on' : 'Shuffle off';
        });
    }
    
    function setArtSpinning(playing) {
        [MinArt, MaxArt, MaxDeskArt].forEach((el) => {
            if (!el) return;
            el.classList.toggle('is-playing', !!playing);
        });
        // همیشه کلاس spin را از ستینگ هم‌خوان کن تا بعد از رفرش بدون toggle کار کند
        try {
            applyMediaStageSpin(!!GetSetting('rotatingHeader'));
        } catch (e) {}
        const stageThumbWrap = document.querySelector('#media-stage .thumbail');
        if (stageThumbWrap && stageThumbWrap.classList.contains('player-art-spin')) {
            stageThumbWrap.classList.toggle('is-playing', !!playing);
        }
    }
    
    function setPlayerWaiting(on) {
        const P = ensurePlayer();
        P.waiting = !!on;
        // جلوگیری از گیر کردن ابدی waiting (بلاک TogglePlayPause)
        if (P._waitingTimer) {
            clearTimeout(P._waitingTimer);
            P._waitingTimer = null;
        }
        if (on) {
            const genAtStart = P.playGen;
            P._waitingTimer = setTimeout(() => {
                P._waitingTimer = null;
                if (!P.waiting) return;
                if (P.playGen !== genAtStart) return; // نسل عوض شده
                console.warn('[HA][waiting-timeout] playback is still waiting after 20s', {
                    gen: P.playGen,
                    id: P.nowPlaying && P.nowPlaying.id,
                    sourceIndex: P.nowPlaying && P.nowPlaying.sourceIndex
                });
            }, 20000);
        }
        UpdateAllPlayButtons();
    }
    
    function cancelSourceStallWatch() {
        const P = ensurePlayer();
    
        if (P._stallWatchTimer) {
            clearTimeout(P._stallWatchTimer);
            P._stallWatchTimer = null;
        }
    
        P._stallWatchAttemptId = null;
    }
    
    function startSourceStallWatch(media) {
        const P = ensurePlayer();
        const NP = P.nowPlaying;
    
        if (!media || !NP || media.paused || media.ended) return;
    
        const gen = P.playGen;
        const attemptId = NP._sourceAttemptId;
        const sourceIndex = NP.sourceIndex;
    
        if (attemptId == null || sourceIndex == null) return;
    
        if (
            P._stallWatchTimer &&
            P._stallWatchAttemptId === attemptId
        ) {
            return;
        }
    
        cancelSourceStallWatch();
        P._stallWatchAttemptId = attemptId;
    
        P._stallWatchTimer = setTimeout(() => {
            P._stallWatchTimer = null;
    
            if (P._stallWatchAttemptId !== attemptId) return;
    
            P._stallWatchAttemptId = null;
    
            if (
                P.playGen !== gen ||
                P.nowPlaying !== NP ||
                NP._sourceAttemptId !== attemptId ||
                NP.sourceIndex !== sourceIndex ||
                GetActiveMediaElement() !== media
            ) {
                return;
            }
    
            if (media.paused || media.ended) return;
            if (media.readyState >= 3) return;
    
            console.warn('[HA][source-stall-timeout] trying next source', {
                id: NP.id,
                type: NP.type,
                sourceIndex,
                attemptId,
                readyState: media.readyState,
                networkState: media.networkState,
                gen
            });
    
            handleSourceFailure(sourceIndex);
    
        }, 30000);
    }

    function bindMediaElement(media) {
        if (!media || media._haBound) return;
        media._haBound = true;
        media.addEventListener('timeupdate', UpdateAllProgress);
        media.addEventListener('loadedmetadata', UpdateAllProgress);
        media.addEventListener('play', () => {
            if (GetActiveMediaElement() !== media) return;
            const P = ensurePlayer();
            if (!P.nowPlaying) return;
            P.nowPlaying.isPlaying = true;
            UpdateAllPlayButtons();
        });
        media.addEventListener('playing', () => {
            if (GetActiveMediaElement() !== media) return;
            const P = ensurePlayer();
            if (!P.nowPlaying) return;
            P._endedAttemptKey = null;
            cancelSourceStallWatch();
            P.nowPlaying.isBuffering = false;
            P.nowPlaying.isSeeking = false;
            P.skipAttempts = 0;
            showPlayerChrome();
            UpdateAllPlayButtons();
            setArtSpinning(true);
            setPlayerWaiting(false);
            const row = P.queue[P.queueIndex];
            if (row) {
                markPlayed(row); // فقط شفل — همان قبلی
                recordPlayHistory(row); // تاریخچه پروفایل
            }
            console.log('[HA][media:playing]', {
                id: P.nowPlaying.id,
                type: P.nowPlaying.type,
                sourceIndex: P.nowPlaying.sourceIndex,
                bit: P.nowPlaying.currentBit,
                gen: P.playGen
            });
        });
        media.addEventListener('waiting', () => {
            if (GetActiveMediaElement() !== media) return;
        
            const P = ensurePlayer();
            if (!P.nowPlaying) return;
        
            P.nowPlaying.isBuffering = true;
            setPlayerWaiting(true);
        
            startSourceStallWatch(media);
        
            setArtSpinning(false);
            UpdateAllPlayButtons();
        });
        media.addEventListener('stalled', () => {
            if (GetActiveMediaElement() !== media) return;
        
            startSourceStallWatch(media);
        });
        media.addEventListener('pause', () => {
            if (GetActiveMediaElement() !== media) return;
            const P = ensurePlayer();
            if (!P.nowPlaying) return;
            if (media.ended) return;
            P.nowPlaying.isPlaying = false;
            if (!P.waiting) {P.nowPlaying.isBuffering = false;}
            UpdateAllPlayButtons();
            setArtSpinning(false);
        });
        media.addEventListener('seeked', () => {
            if (GetActiveMediaElement() !== media) return;
            const P = ensurePlayer();
            if (!P.nowPlaying) return;
            P.nowPlaying.isSeeking = false;
            if (media.readyState >= 3 || (media.paused && !P.waiting)) {
                P.nowPlaying.isBuffering = false;setPlayerWaiting(false);
            } else if (!media.paused) {P.nowPlaying.isBuffering = true;}
            UpdateAllProgress();
            UpdateAllPlayButtons();
            setArtSpinning(
                !media.paused &&
                !P.waiting &&
                !P.nowPlaying.isBuffering
            );
        });
        media.addEventListener('seeking', () => {
            if (GetActiveMediaElement() !== media) return;
            const P = ensurePlayer();
            if (!P.nowPlaying) return;
            P.nowPlaying.isSeeking = true;
            if (!media.paused && media.readyState < 3) {
                P.nowPlaying.isBuffering = true;
                setPlayerWaiting(true);
            }
            UpdateAllPlayButtons();
            setArtSpinning(false);
        });
        media.addEventListener('ended', () => {
            if (GetActiveMediaElement() !== media) {
                console.log('[HA][media:ended] ignored on inactive element');
                return;
            }
            const P = ensurePlayer();
            const NP = P.nowPlaying;
            if (!NP || !media.ended) return;
            const endedKey = String(P.playGen) + ':' +
                String(NP._sourceAttemptId || 0);
            if (P._endedAttemptKey === endedKey) return;
            P._endedAttemptKey = endedKey;
            NP.isPlaying = false;
            NP.isBuffering = false;
            setArtSpinning(false);
            PlayNext(false);
        });
    }
    
    function wireOnce(el, event, handler) {
        if (!el || el['_ha_' + event]) return;
        el['_ha_' + event] = true;
        el.addEventListener(event, handler);
    }
    
    // shell UI (بدون تغییر منطق قبلی)
    function showPlayerChrome() {
        if (MinPly && !(MaxPly && MaxPly.classList.contains('translate-to-up'))) {
            MinPly.classList.remove('translate-to-down', 'vis-none');
            MinPly.classList.add('translate-to-up');
        }
        if (MaxDeskPly) {
            MaxDeskPly.classList.remove('translate-to-down', 'vis-none');
            MaxDeskPly.classList.add('is-active', 'translate-to-up');
        }
    }
    
    function MinMiz(e) {
        if (!e) return;
        e.classList.remove('translate-to-up');
        e.classList.add('translate-to-down');
    }
    function MaxMiz(e) {
        if (!e) return;
        e.classList.remove('translate-to-down', 'vis-none');
        e.classList.add('translate-to-up');
    }

    /**
     * CRML — maximum-player-mobile
     * فقط اگر آیتم lyrics داشته باشد نمایش داده می‌شود
     */
    function CRML(item) {
        const box = document.getElementById('mini-lyric');
        if (!box) return;
    
        item = item || (ensurePlayer().nowPlaying && ensurePlayer().nowPlaying.item);
    
        if (!item || !LyricsEngine.hasLyrics(item)) {
            box.classList.add('vis-none');
            box.innerHTML = '';
            try {
                const prev = box.querySelector('.mini-lyric-body');
                if (prev) LyricsEngine.unmount(prev);
            } catch (e) {}
            return;
        }
    
        // Lyrics قبلاً توسط mountDefaults بارگذاری شده است.
        const mode = LyricsEngine.synced ? 'sync' : 'static';
        const view = LyricsEngine.synced ? 'focus' : 'static';
        box.classList.remove('vis-none');
        let head = box.querySelector('.mini-lyric-head');
        let bodyEl = box.querySelector('.mini-lyric-body');
        if (!head || !bodyEl) {
            box.innerHTML = '';
            head = OA(document.createElement('div'), { className: 'mini-lyric-head' });
            head.append(
                OA(document.createElement('span'), { className: 'ml-title', innerHTML: 'Lyric' }),
                OA(document.createElement('span'), { className: 'ml-lang', innerHTML: '' })
            );
            bodyEl = OA(document.createElement('div'), { className: 'mini-lyric-body' });
            box.append(head, bodyEl);
        }
        const langEl = head.querySelector('.ml-lang');
        if (langEl) langEl.innerHTML = langLabel(LyricsEngine.lang || 'fa', 'short');
        LyricsEngine.mount(bodyEl, mode, view);
        if (!box._haLyrClick) {
            box._haLyrClick = true;
            box.addEventListener('click', () => openMaxLyricsPanel());
        }
        const titleEl = document.getElementById('max-lyrics-title');
        if (titleEl) titleEl.innerHTML = item.name || '';
        const maxBody = document.getElementById('max-lyrics-body');
        if (maxBody) {
            LyricsEngine.mount(maxBody, mode, LyricsEngine.synced ? 'normal' : 'static');
        }
    }

    function isMaxLyricsOpen() {
        const panel = document.getElementById('maximum-player-lyrics');
        return !!(panel && panel.classList.contains('is-open'));
    }

    /** فقط پنل لیریک — CRQT نه؛ اگر max از قبل برای کیو باز نبود با بستن لیریک دوباره پایین می‌رود */
    function openMaxLyricsPanel() {
        const P = ensurePlayer();
        const item = P.nowPlaying && P.nowPlaying.item;
        if (!item || !LyricsEngine.hasLyrics(item)) return;
        CRML(item);
        try {
            // آیا قبل از لیریک، max برای پلی‌لیست/کیو عمداً باز بود؟
            const maxUp = !!(MaxPly && MaxPly.classList.contains('translate-to-up'));
            const onlyLyricsBefore = !!(MaxPly && MaxPly.classList.contains('ha-lyrics-only'));
            if (MaxPly) {
                MaxPly._haQueueContext = maxUp && !onlyLyricsBefore;
                MaxPly.classList.add('ha-lyrics-only');
            }
            MaxMiz(MaxPly);
            MinMiz(MinPly);
        } catch (e) {}
        const panel = document.getElementById('maximum-player-lyrics');
        if (!panel) return;
        panel.classList.remove('vis-none');
        panel.classList.add('is-open');
        const titleEl = document.getElementById('max-lyrics-title');
        if (titleEl) titleEl.innerHTML = item.name || '';
        const body = document.getElementById('max-lyrics-body');
        if (body) {
            const mode = LyricsEngine.synced ? 'sync' : 'static';
            LyricsEngine.mount(body, mode, LyricsEngine.synced ? 'normal' : 'static');
            try {
                const media = GetActiveMediaElement();
                LyricsEngine.sync(media ? (media.currentTime || 0) : 0);
            } catch (e) {}
        }
    }

    /**
     * PlayList: فقط کیو را لانچ کن.
     * اگر لیریک باز است اول فقط لیریک مینیمایز شود، بعد کیو دیده شود.
     */
    function openMaxQueuePanel() {
        if (isMaxLyricsOpen()) {
            // بستن لیریک بدون پایین آوردن max — چون خودمان کیو را باز می‌کنیم
            const panel = document.getElementById('maximum-player-lyrics');
            if (panel) {
                panel.classList.remove('is-open');
                panel.classList.add('vis-none');
            }
            if (MaxPly) {
                MaxPly._haQueueContext = true;
                MaxPly.classList.remove('ha-lyrics-only');
            }
        }
        try {
            if (MaxPly) {
                MaxPly._haQueueContext = true;
                MaxPly.classList.remove('ha-lyrics-only');
            }
            MaxMiz(MaxPly);
            MinMiz(MinPly);
            CRQT();
            const item = ensurePlayer().nowPlaying && ensurePlayer().nowPlaying.item;
            if (item) CRML(item);
        } catch (e) {}
    }

    /**
     * مینیمایز فقط لیریک.
     * اگر max فقط برای لیریک باز شده بود → شل max هم پایین می‌رود (کیو لانچ نمی‌ماند).
     * اگر قبلش پلی‌لیست باز بود → فقط لیریک بسته می‌شود و کیو می‌ماند.
     */
    function closeMaxLyricsPanel() {
        const panel = document.getElementById('maximum-player-lyrics');
        if (!panel) return;
        panel.classList.remove('is-open');
        panel.classList.add('vis-none');
        const keepQueue = !!(MaxPly && MaxPly._haQueueContext);
        if (MaxPly) MaxPly.classList.remove('ha-lyrics-only');
        if (!keepQueue) {
            MinMiz(MaxPly);
            MaxMiz(MinPly);
        }
        if (MaxPly) MaxPly._haQueueContext = false;
    }

    /** مینیمایز هدر کیو / max */
    function minimizeMaxToMini() {
        if (MaxPly) {
            MaxPly.classList.remove('ha-lyrics-only');
            MaxPly._haQueueContext = false;
        }
        const panel = document.getElementById('maximum-player-lyrics');
        if (panel) {
            panel.classList.remove('is-open');
            panel.classList.add('vis-none');
        }
        MinMiz(MaxPly);
        MaxMiz(MinPly);
    }

    function openMaxFromMini() {
        if (MaxPly) {
            MaxPly.classList.remove('ha-lyrics-only');
            MaxPly._haQueueContext = true;
        }
        const panel = document.getElementById('maximum-player-lyrics');
        if (panel) {
            panel.classList.remove('is-open');
            panel.classList.add('vis-none');
        }
        MaxMiz(MaxPly);
        MinMiz(MinPly);
        CRQT();
        try {
            const item = ensurePlayer().nowPlaying && ensurePlayer().nowPlaying.item;
            if (item) CRML(item);
        } catch (e) {}
    }
    function closePlaybackChrome() {
        if (MinPly) {
            MinPly.classList.remove('translate-to-up');
            MinPly.classList.add('translate-to-down');
        }
        if (MaxPly) {
            MaxPly.classList.remove('translate-to-up');
            MaxPly.classList.add('translate-to-down');
        }
        if (MaxDeskPly) {
            MaxDeskPly.classList.add('vis-none');
            MaxDeskPly.classList.remove('is-active');
        }
        if (Audio) Audio.pause();
        if (Video) Video.pause();
    }
    
    function InitMediaPlayers() {
        bindMediaElement(Audio);
        bindMediaElement(Video);
        
    
        const transportSelector = [
            '#play',
            '.maximum-player-desktop .play-pause',
            '.maximum-player-mobile .play-pause',
            '#player-box #play',
            '#player-box .play-pause'
        ].join(', ');
        document.querySelectorAll(transportSelector).forEach((btn) => {
            wireOnce(btn, 'click', (ev) => {
                ev.preventDefault();
                ev.stopPropagation();
                TogglePlayPause();
            });
        });
        document.querySelectorAll('.play-next, #next').forEach((btn) => {
            wireOnce(btn, 'click', () => PlayNext(false));
        });
        document.querySelectorAll('.play-prev, #prev').forEach((btn) => {
            wireOnce(btn, 'click', () => PlayPrevious());
        });
        document.querySelectorAll('#repeat, .repeat').forEach((el) => {
            wireOnce(el, 'click', () => cycleRepeatMode());
        });
        document.querySelectorAll('#shuffle, .btn-shuffle').forEach((el) => {
            wireOnce(el, 'click', () => toggleShuffle());
        });
        const fsBtn = document.getElementById('fullscreen');
        if (fsBtn) wireOnce(fsBtn, 'click', () => openPlayerShell());
        
        const backBtn = document.getElementById('BackToHome');
        if (backBtn) wireOnce(backBtn, 'click', () => closePlayerShell());
    
        if (!document._haSeekInput) {
            document._haSeekInput = true;

            const isSeekEl = (t) =>
                t &&
                t.classList &&
                (t.classList.contains('video-inline-seek') || t.classList.contains('form-range'));

            const beginSeek = (ev) => {
                const t = ev.target;
                if (!isSeekEl(t)) return;
                const P = ensurePlayer();
                P._seeking = true;
                t._haSeeking = true;
                revealPlayerControls();
            };
            const endSeek = (ev) => {
                const t = ev.target;
                if (!isSeekEl(t) && !(ensurePlayer()._seeking)) return;
                const P = ensurePlayer();
                P._seeking = false;
                if (t && t.classList) t._haSeeking = false;
                document.querySelectorAll('.video-inline-seek, .form-range').forEach((el) => {
                    el._haSeeking = false;
                });
                UpdateAllProgress();
            };
            const applySeek = (ev) => {
                const t = ev.target;
                if (!isSeekEl(t)) return;
                const media = GetActiveMediaElement();
                if (!media || !media.duration || media.error) return;
                if (!(media.currentSrc || media.getAttribute('src'))) return;
                const ratio = parseFloat(t.value);
                if (!Number.isFinite(ratio)) return;
                try {
                    media.currentTime = (ratio / 100) * media.duration;
                } catch (e) {}
                // نمایش زمان در حین درگ
                document.querySelectorAll('.current-time').forEach((el) => {
                    el.innerHTML = FormatTime(media.currentTime || 0);
                });
                if (MinSkb) MinSkb.style.width = ratio + '%';
            };

            document.addEventListener('pointerdown', beginSeek, true);
            document.addEventListener('touchstart', beginSeek, { capture: true, passive: true });
            document.addEventListener('mousedown', beginSeek, true);
            document.addEventListener('pointercancel', endSeek, true);
            document.addEventListener('touchend', endSeek, true);
            document.addEventListener('mouseup', endSeek, true);
            document.addEventListener('touchcancel', endSeek, true);
            document.addEventListener('pointerup', endSeek, true);
            document.addEventListener('input', applySeek);
            document.addEventListener('change', applySeek);
        }
    
        if (MinArt) wireOnce(MinArt, 'click', openMaxFromMini);
        if (MinTxs) wireOnce(MinTxs, 'click', openMaxFromMini);
        if (MinPlyBtn && MinPlyBtn.length >= 4) {
            wireOnce(MinPlyBtn[0], 'click', () => PlayPrevious());
            wireOnce(MinPlyBtn[1], 'click', (ev) => {
                ev.preventDefault();
                ev.stopPropagation();
                TogglePlayPause();
            });
            wireOnce(MinPlyBtn[2], 'click', () => PlayNext(false));
            wireOnce(MinPlyBtn[3], 'click', () => closePlaybackChrome());
        }
        // مینیمایز هدر کیو → فقط max/queue (لیریک را نمی‌بندد)
        if (MaxQueHdrBtns && MaxQueHdrBtns.length >= 1) {
            wireOnce(MaxQueHdrBtns[0], 'click', () => minimizeMaxToMini());
        }

        // مینیمایز هدر لیریک → فقط خود پنل لیریک
        const maxLyrMin = document.getElementById('max-lyrics-minimize');
        if (maxLyrMin) wireOnce(maxLyrMin, 'click', () => closeMaxLyricsPanel());

        // موبایل ردیف دوم:
        // [1] هنرمندان | [2] مولتی‌لیریک | [3] دانلود CRBW | [4] فول‌اسکرین پلیر
        if (MaxMobPly) {
            const rows = MaxMobPly.querySelectorAll('.buttons.m-top-1');
            if (rows.length >= 2) {
                const btns = rows[1].querySelectorAll('.button');
                const artBtn = btns[1];
                const lyrBtn = btns[2];
                const donBtn = btns[3];
                const fsBtn = btns[4];
                if (artBtn) {
                    wireOnce(artBtn, 'click', () => {
                        const np = ensurePlayer().nowPlaying;
                        if (!np || !np.item || np.item.id == null) return;
                        const typ = (np.item.meta && np.item.meta.type) || np.type || 'song';
                        CRBW(np.item.id, typ, 'art', { fresh: true });
                    });
                }
                if (lyrBtn) {
                    wireOnce(lyrBtn, 'click', () => {
                        const np = ensurePlayer().nowPlaying;
                        if (!np || !np.item || np.item.id == null) return;
                        const typ = (np.item.meta && np.item.meta.type) || np.type || 'song';
                        CRBW(np.item.id, typ, 'lyr', { fresh: true });
                    });
                }
                if (donBtn) {
                    wireOnce(donBtn, 'click', () => {
                        const np = ensurePlayer().nowPlaying;
                        if (!np || !np.item || np.item.id == null) return;
                        const typ = (np.item.meta && np.item.meta.type) || np.type || 'song';
                        CRBW(np.item.id, typ, 'don', { fresh: true });
                    });
                }
                if (fsBtn) {
                    wireOnce(fsBtn, 'click', () => openPlayerShell());
                }
            }
        }

        if (MaxDeskBtns && MaxDeskBtns.length >= 5) {
            wireOnce(MaxDeskBtns[0], 'click', () => cycleRepeatMode());
            wireOnce(MaxDeskBtns[1], 'click', () => PlayPrevious());
            wireOnce(MaxDeskBtns[3], 'click', () => PlayNext(false));
            wireOnce(MaxDeskBtns[4], 'click', () => toggleShuffle());
        }

        // دسکتاپ details — مستقل؛ PlayList فقط اگر لیریک باز باشد اول آن را می‌بندد
        if (MaxDeskDtls && MaxDeskDtls.length >= 1) {
            wireOnce(MaxDeskDtls[0], 'click', () => openMaxQueuePanel());
            if (MaxDeskDtls[1]) wireOnce(MaxDeskDtls[1], 'click', () => openMaxLyricsPanel());
            if (MaxDeskDtls[2]) wireOnce(MaxDeskDtls[2], 'click', () => openPlayerShell());
            if (MaxDeskDtls[3]) wireOnce(MaxDeskDtls[3], 'click', () => closePlaybackChrome());
        }
        if (MaxMobMin) wireOnce(MaxMobMin, 'click', () => minimizeMaxToMini());
        if (MaxMobBtn && MaxMobBtn.length >= 5) {
            wireOnce(MaxMobBtn[0], 'click', () => cycleRepeatMode());
            wireOnce(MaxMobBtn[1], 'click', () => PlayPrevious());
            wireOnce(MaxMobBtn[3], 'click', () => PlayNext(false));
            wireOnce(MaxMobBtn[4], 'click', () => toggleShuffle());
        }
        if (MaxQue && !MaxQue._haNav) {
            MaxQue._haNav = true;
            MaxQue.addEventListener('click', (ev) => {
                let a = ev.target;
                while (a && a !== MaxQue) {
                    if (a.tagName === 'A' && a.getAttribute('href')) break;
                    a = a.parentNode;
                }
                if (!a || a === MaxQue) return;
                const href = a.getAttribute('href');
                if (!href || href === '#' || href.indexOf('javascript:') === 0) return;
                if (a.host && a.host !== location.host) return;
                ev.preventDefault();
                ev.stopPropagation();
                minimizeMaxToMini();
                chp(href);
            });
        }
        UpdateRepeatShuffleUI();
    }
    
    CRSB();
    CRTB();
    try { CRNB(); } catch (e) {}
    try { CRFT(); } catch (e) {}
    CRPL();
    InitMediaPlayers();

    function CRTM(t){
        
        const tms = OA(document.createElement("div"), {className: "toast-message show"});
        const spn = OA(document.createElement("span"), {innerHTML:t});
        tms.append(spn);
        document.body.append(tms);
        setTimeout(() => {
            tms.className = tms.className.replace("show", "");
            tms.remove();
          }, 3000);
    }
}();
</script>
</body>
</html>
<?php
if (isset($conn) && $conn instanceof mysqli) {$conn->close();}
?>
