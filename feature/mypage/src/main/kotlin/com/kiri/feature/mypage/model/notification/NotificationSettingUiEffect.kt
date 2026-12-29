package com.kiri.feature.mypage.model.notification

// ViewModel → 화면 으로 전달하는 일회성 동작 (화면 이동, 안내 등)
sealed interface NotificationSettingUiEffect {
    // 마이페이지로 돌아간다
    data object NavigateBack : NotificationSettingUiEffect

    // 저장된 설정을 불러오지 못했다
    data object ShowLoadError : NotificationSettingUiEffect

    // 바꾼 설정을 저장하지 못해 이전 값으로 되돌렸다
    data object ShowSaveError : NotificationSettingUiEffect
}
