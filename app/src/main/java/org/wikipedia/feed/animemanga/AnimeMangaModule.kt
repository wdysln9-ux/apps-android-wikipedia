package org.wikipedia.feed.animemanga

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.wikipedia.R
import org.wikipedia.compose.components.FadeInAsyncImage
import org.wikipedia.compose.theme.WikipediaTheme
import org.wikipedia.dataclient.WikiSite
import org.wikipedia.feed.CommunityModuleContainer
import org.wikipedia.page.PageTitle
import org.wikipedia.util.StringUtil
import org.wikipedia.views.imageservice.ImageService

@Composable
fun AnimeMangaModule(
    wikiSite: WikiSite,
    pages: List<PageTitle>,
    onPageClick: (PageTitle) -> Unit,
    onHideCardClick: () -> Unit,
    onHideModuleClick: () -> Unit,
    onCardImpression: () -> Unit
) {
    CommunityModuleContainer(
        wikiSite = wikiSite,
        titleResId = R.string.home_feed_anime_manga_title,
        subTitleResId = R.string.home_feed_anime_manga_subtitle,
        onHideCardClick = onHideCardClick,
        onHideModuleClick = onHideModuleClick,
        onCardInView = onCardImpression
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            pages.chunked(2).forEach { rowPages ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowPages.forEach { page ->
                        ArticleTile(
                            page = page,
                            onClick = onPageClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowPages.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ArticleTile(
    page: PageTitle,
    onClick: (PageTitle) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val title = StringUtil.fromHtml(page.displayText.ifBlank { page.text.replace('_', ' ') })
        .toString().trim()
    val excerpt = page.extract?.let { StringUtil.fromHtml(it).toString().trim() }.orEmpty()
    val imageModel = page.thumbUrl?.let { ImageService.getRequest(context, url = it) }
    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .background(WikipediaTheme.colors.backgroundColor)
            .clickable { onClick(page) }
    ) {
        if (imageModel != null) {
            FadeInAsyncImage(
                model = imageModel,
                placeholder = ColorPainter(WikipediaTheme.colors.paperColor),
                error = ColorPainter(WikipediaTheme.colors.paperColor),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(116.dp)
            )
        } else {
            Box(
                modifier = Modifier.fillMaxWidth().height(116.dp)
                    .background(WikipediaTheme.colors.paperColor).padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    color = WikipediaTheme.colors.primaryColor,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().height(92.dp).padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = WikipediaTheme.colors.primaryColor,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (excerpt.isNotBlank()) {
                Text(
                    text = excerpt,
                    color = WikipediaTheme.colors.secondaryColor,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
