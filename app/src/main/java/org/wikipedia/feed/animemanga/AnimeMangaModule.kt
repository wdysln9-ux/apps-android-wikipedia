package org.wikipedia.feed.animemanga

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.Dp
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
fun AnimeMangaModule(wikiSite: WikiSite, pages: List<PageTitle>, onPageClick: (PageTitle) -> Unit,
    onHideCardClick: () -> Unit, onHideModuleClick: () -> Unit, onCardImpression: () -> Unit) {
    CommunityModuleContainer(wikiSite = wikiSite, titleResId = R.string.home_feed_anime_manga_title,
        subTitleResId = R.string.home_feed_anime_manga_subtitle, onHideCardClick = onHideCardClick,
        onHideModuleClick = onHideModuleClick, onCardInView = onCardImpression) {
        Column(Modifier.fillMaxWidth().padding(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            pages.chunked(2).forEachIndexed { section, group ->
                when (section % 10) {
                    0 -> { Tile(group[0], onPageClick, Modifier.padding(horizontal = 16.dp), 210.dp, featured = true)
                        group.drop(1).forEach { Tile(it, onPageClick, Modifier.padding(horizontal = 16.dp), horizontal = true) } }
                    1 -> Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        group.forEach { Tile(it, onPageClick, Modifier.width(148.dp), 164.dp) }
                    }
                    2 -> { Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        group.take(2).forEach { Tile(it, onPageClick, Modifier.weight(1f), 116.dp) } }
                        group.drop(2).forEach { Tile(it, onPageClick, Modifier.padding(horizontal = 16.dp), horizontal = true) } }
                    3 -> group.forEachIndexed { index, page -> Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${section * 2 + index + 1}", color = WikipediaTheme.colors.progressiveColor, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
                        Tile(page, onPageClick, Modifier.weight(1f), horizontal = true) } }
                    4 -> { Tile(group[0], onPageClick, Modifier.padding(horizontal = 16.dp), 170.dp)
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            group.drop(1).forEach { Tile(it, onPageClick, Modifier.width(132.dp), 110.dp) } } }
                    5 -> group.forEachIndexed { index, page -> Tile(page, onPageClick, Modifier.padding(horizontal = 16.dp), 142.dp, horizontal = index % 2 == 1) }
                    6 -> Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Tile(group[0], onPageClick, Modifier.weight(1.3f), 190.dp, featured = true)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            group.drop(1).forEach { Tile(it, onPageClick, Modifier.fillMaxWidth(), 86.dp) } } }
                    7 -> group.forEach { Tile(it, onPageClick, Modifier.padding(horizontal = 16.dp), horizontal = true) }
                    8 -> group.forEach { Tile(it, onPageClick, Modifier.padding(horizontal = 16.dp), 190.dp, featured = true) }
                    else -> { Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        group.take(2).forEach { Tile(it, onPageClick, Modifier.weight(1f), 130.dp) } }
                        group.drop(2).forEach { Tile(it, onPageClick, Modifier.padding(horizontal = 16.dp), horizontal = true) } }
                }
            }
        }
    }
}

@Composable
private fun Tile(page: PageTitle, onClick: (PageTitle) -> Unit, modifier: Modifier = Modifier,
    imageHeight: Dp = 112.dp, horizontal: Boolean = false, featured: Boolean = false) {
    val context = LocalContext.current
    val title = page.displayText.ifBlank { page.text.replace('_', ' ') }
    val excerpt = page.extract?.let { StringUtil.fromHtml(it).toString() }.orEmpty()
    val model = page.thumbUrl?.let { ImageService.getRequest(context, url = it) }
    val shape = RoundedCornerShape(12.dp)
    if (horizontal) {
        Row(modifier.fillMaxWidth().clip(shape).background(WikipediaTheme.colors.backgroundColor)
            .clickable { onClick(page) }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (model != null) FadeInAsyncImage(model = model, placeholder = ColorPainter(WikipediaTheme.colors.backgroundColor),
                error = ColorPainter(WikipediaTheme.colors.backgroundColor), contentDescription = title,
                contentScale = ContentScale.Crop, modifier = Modifier.size(88.dp).clip(RoundedCornerShape(8.dp)))
            else Box(Modifier.size(88.dp).background(WikipediaTheme.colors.paperColor), contentAlignment = Alignment.Center) {
                Text("W", color = WikipediaTheme.colors.secondaryColor, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(title, color = WikipediaTheme.colors.primaryColor, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (excerpt.isNotBlank()) Text(excerpt, color = WikipediaTheme.colors.secondaryColor,
                    style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp))
            }
        }
    } else {
        Column(modifier.clip(shape).background(WikipediaTheme.colors.backgroundColor).clickable { onClick(page) }) {
            if (model != null) Box {
                FadeInAsyncImage(model = model, placeholder = ColorPainter(WikipediaTheme.colors.backgroundColor),
                    error = ColorPainter(WikipediaTheme.colors.backgroundColor), contentDescription = title,
                    contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(imageHeight))
                if (featured) Box(Modifier.align(Alignment.BottomStart).fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.55f)).padding(12.dp)) {
                    Text(title, color = Color.White, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis) }
            } else Box(Modifier.fillMaxWidth().height(imageHeight).background(WikipediaTheme.colors.paperColor).padding(14.dp),
                contentAlignment = Alignment.CenterStart) {
                Text(title, color = WikipediaTheme.colors.primaryColor,
                    style = if (featured) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis) }
            if (!featured) Column(Modifier.padding(10.dp)) {
                Text(title, color = WikipediaTheme.colors.primaryColor, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (excerpt.isNotBlank()) Text(excerpt, color = WikipediaTheme.colors.secondaryColor,
                    style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}
