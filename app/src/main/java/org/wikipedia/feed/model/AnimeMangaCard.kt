package org.wikipedia.feed.model

import org.wikipedia.dataclient.WikiSite
import org.wikipedia.page.PageTitle
import org.wikipedia.settings.homefeed.CommunityModuleType

class AnimeMangaCard(val pages: List<PageTitle>, val age: Int, wiki: WikiSite) : WikiSiteCard(wiki) {
    override fun moduleKey(): String = CommunityModuleType.ANIME_MANGA.name
    override fun dismissHashCode(): Int = age + wikiSite().hashCode() + moduleKey().hashCode()
}
