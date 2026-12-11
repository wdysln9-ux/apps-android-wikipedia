package org.wikipedia.feed.animemanga

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
    if (pages.isEmpty()) {
        return
    }

    val featuredPage = pages.first()
    val carouselPages = pages.drop(1).take(6)
    val normalPages = pages.drop(7)

    CommunityModuleContainer(
        wikiSite = wikiSite,
        titleResId = R.string.home_feed_anime_manga_title,
        subTitleResId = R.string.home_feed_anime_manga_subtitle,
        onHideCardClick = onHideCardClick,
        onHideModuleClick = onHideModuleClick,
        onCardInView = onCardImpression
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionLabel(R.string.home_feed_anime_manga_featured)
                FeaturedArticle(
                    page = featuredPage,
                    onClick = onPageClick
                )
            }

            if (carouselPages.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionLabel(R.string.home_feed_anime_manga_carousel)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Spacer(Modifier.width(4.dp))
                        carouselPages.forEach { page ->
                            CarouselArticle(
                                page = page,
                                onClick = onPageClick
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                }
            }

            if (normalPages.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionLabel(R.string.home_feed_anime_manga_normal)
                    normalPages.forEachIndexed { index, page ->
                        NormalArticle(
                            page = page,
                            onClick = onPageClick
                        )
                        if (index != normalPages.lastIndex) {
                            androidx.compose.material3.HorizontalDivider(
                                color = WikipediaTheme.colors.borderColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(stringRes: Int) {
    Text(
        text = androidx.compose.ui.res.stringResource(stringRes),
        color = WikipediaTheme.colors.secondaryColor,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun FeaturedArticle(
    page: PageTitle,
    onClick: (PageTitle) -> Unit
) {
    val title = articleTitle(page)
    val excerpt = articleExcerpt(page)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(WikipediaTheme.colors.backgroundColor)
            .clickable { onClick(page) }
    ) {
        ArticleArtwork(
            page = page,
            title = title,
            modifier = Modifier.fillMaxWidth().height(184.dp)
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                color = WikipediaTheme.colors.primaryColor,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (excerpt.isNotBlank()) {
                Text(
                    text = excerpt,
                    color = WikipediaTheme.colors.secondaryColor,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CarouselArticle(
    page: PageTitle,
    onClick: (PageTitle) -> Unit
) {
    val title = articleTitle(page)
    val excerpt = articleExcerpt(page)
    Column(
        modifier = Modifier
            .width(168.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(WikipediaTheme.colors.backgroundColor)
            .clickable { onClick(page) }
    ) {
        ArticleArtwork(
            page = page,
            title = title,
            modifier = Modifier.fillMaxWidth().aspectRatio(1.35f)
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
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
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun NormalArticle(
    page: PageTitle,
    onClick: (PageTitle) -> Unit
) {
    val title = articleTitle(page)
    val excerpt = articleExcerpt(page)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick(page) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ArticleArtwork(
            page = page,
            title = title,
            modifier = Modifier
                .width(88.dp)
                .height(76.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        Column(
            modifier = Modifier.weight(1f).padding(start = 12.dp),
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
        Text(
            text = "›",
            color = WikipediaTheme.colors.secondaryColor,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
private fun ArticleArtwork(
    page: PageTitle,
    title: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageModel = page.thumbUrl?.let { runCatching { ImageService.getRequest(context, url = it) }.getOrNull() }
    if (imageModel != null) {
        FadeInAsyncImage(
            model = imageModel,
            placeholder = ColorPainter(WikipediaTheme.colors.paperColor),
            error = ColorPainter(WikipediaTheme.colors.paperColor),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(WikipediaTheme.colors.paperColor).padding(12.dp),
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
}

private fun articleTitle(page: PageTitle): String =
    StringUtil.fromHtml(page.displayText.ifBlank { page.text.replace('_', ' ') }).toString().trim()

private fun articleExcerpt(page: PageTitle): String =
    (page.extract?.takeIf { it.isNotBlank() } ?: page.description.orEmpty())
        .let { StringUtil.fromHtml(it).toString().trim() }
