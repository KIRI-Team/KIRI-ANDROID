package com.kiri.feature.place.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kiri.domain.place.model.PlaceFilters
import com.kiri.feature.place.R
import com.kiri.uikit.KiriTypography
import com.kiri.uikit.color.KiriColor

/**
 * Figma 11516:28758 "미션 둘러보기" 제목과 필터 아이콘.
 * 아이콘(24)은 44dp 터치 영역 가운데에 둔다. 줄 높이가 44라서 위 11dp·아래 1dp를 더하면
 * 끼리픽과 21, 첫 카드와 11 떨어진 Figma 위치와 같아진다.
 */
@Composable
internal fun PlaceMissionHeader(filters: PlaceFilters, onFilter: () -> Unit) {
    val active = filters.activeCount > 0
    Row(
        Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 11.dp, bottom = 1.dp).height(44.dp)
            .testTag("place_mission_header"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "미션 둘러보기",
            color = KiriColor.Text.Secondary,
            style = KiriTypography.TitleMedium.copy(lineHeight = 23.sp),
        )
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.size(44.dp)
                .clickable(role = Role.Button, onClickLabel = "상세 필터 열기", onClick = onFilter)
                .semantics { selected = active }
                .testTag("place_filters"),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(R.drawable.kiri_filter_action),
                contentDescription = "상세 필터",
                modifier = Modifier.size(width = 19.dp, height = 20.dp),
                colorFilter = ColorFilter.tint(if (active) KiriColor.Icon.Accent else KiriColor.Icon.Secondary),
            )
        }
    }
}
