package com.bugenzhao.mnga.ui.screens.topicdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * 可折叠回复区（热门回复 / 楼中楼评论）卡片的统一几何参数：卡片距屏幕左右各
 * 18dp（正文列 16dp 行内边距 + 2dp），内容再内缩 12dp，圆角 14dp。
 */
internal val ReplyBandInset = 18.dp
internal val ReplyBandInnerPadding = 12.dp
internal val ReplyBandRadius = 14.dp

/** 卡片头部/单行圆角形状：收起时四角全圆，展开时只圆顶部两角。 */
internal fun replyBandCardShape(collapsed: Boolean): RoundedCornerShape =
    if (collapsed) {
        RoundedCornerShape(ReplyBandRadius)
    } else {
        RoundedCornerShape(topStart = ReplyBandRadius, topEnd = ReplyBandRadius)
    }

/**
 * 可折叠回复区卡片的头部：图标 + 标题 + 可选数量 + 右侧渐隐细线 + 折叠箭头，
 * 整行可点按收起/展开。[accent] 统一给图标、标题、数量、分隔线和箭头着色；
 * [shape] 只用于裁剪点按水波纹（与卡片该行的圆角对齐）。
 */
@Composable
internal fun ReplyBandHeader(
    icon: ImageVector,
    title: String,
    count: Int?,
    accent: Color,
    collapsed: Boolean,
    shape: Shape,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onToggle)
            .padding(
                start = ReplyBandInnerPadding,
                end = ReplyBandInnerPadding,
                top = 10.dp,
                bottom = 8.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
            tint = accent,
        )
        Spacer(Modifier.width(5.dp))
        Text(
            title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
        )
        if (count != null) {
            Spacer(Modifier.width(6.dp))
            Text(
                count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = accent.copy(alpha = 0.6f),
            )
        }
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.3f), accent.copy(alpha = 0f)),
                    )
                ),
        )
        Spacer(Modifier.width(6.dp))
        Icon(
            if (collapsed) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = accent,
        )
    }
}

/** 卡片内相邻条目之间的细分隔线：与卡片两侧内边距对齐。 */
@Composable
internal fun ReplyBandDivider(accent: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .padding(horizontal = ReplyBandInnerPadding)
            .fillMaxWidth()
            .height(1.dp)
            .background(accent.copy(alpha = 0.22f)),
    )
}
