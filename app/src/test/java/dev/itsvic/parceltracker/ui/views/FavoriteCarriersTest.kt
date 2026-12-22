// SPDX-License-Identifier: GPL-3.0-or-later
package dev.itsvic.parceltracker.ui.views

import dev.itsvic.parceltracker.api.serviceOptions
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteCarriersTest {
  @Test
  fun favoritesStayVisibleAndFormatMatchesLeadEachGroup() {
    val choices = serviceOptions.take(5)
    val (a, b, c, d, e) = choices
    val favorites = setOf(b.name, d.name, "REMOVED")
    assertEquals(listOf(d, b, e, a, c), orderCarriers(choices, favorites) { it == e || it == d })
    assertEquals(listOf(b, d, a, c, e), orderCarriers(choices, favorites) { false })
  }

  @Test
  fun clearingFavoritesRestoresTheOriginalSuggestions() {
    val last = serviceOptions.last()
    val expected = listOf(last) + serviceOptions.dropLast(1)
    for (favorites in
        listOf(emptySet(), setOf("REMOVED"), serviceOptions.map { it.name }.toSet())) {
      assertEquals(expected, orderCarriers(serviceOptions, favorites) { it == last })
    }
  }
}
