package com.shinki.store.ui

import android.app.Activity
import android.content.Intent
import com.shinki.store.CartActivity
import com.shinki.store.CatalogActivity
import com.shinki.store.FavoritesActivity
import com.shinki.store.ItemActivity
import com.shinki.store.MainActivity
import com.shinki.store.ProfileActivity
import com.shinki.store.databinding.IncludeAppFooterBinding
import com.shinki.store.databinding.IncludeAppHeaderBinding

enum class FooterTab {
    FAVORITES, CART, PROFILE
}

fun IncludeAppHeaderBinding.setupHeader(
    activity: Activity,
    onMenuClick: () -> Unit = { activity.startActivity(Intent(activity, CatalogActivity::class.java)) },
    onLogoClick: () -> Unit = {
        activity.startActivity(
            Intent(activity, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        )
    }
) {
    btnCatalogMenu.setOnClickListener { onMenuClick() }
    headerLogo.setOnClickListener { onLogoClick() }
}

fun IncludeAppFooterBinding.setupFooter(
    activity: Activity,
    active: FooterTab? = null
) {
    footerFavorites.setOnClickListener {
        activity.startActivity(Intent(activity, FavoritesActivity::class.java))
    }
    footerCart.setOnClickListener {
        activity.startActivity(Intent(activity, CartActivity::class.java))
    }
    footerProfile.setOnClickListener {
        activity.startActivity(Intent(activity, ProfileActivity::class.java))
    }
    val dim = 0.35f
    footerFavorites.alpha = if (active == FooterTab.FAVORITES) 1f else dim
    footerCart.alpha = if (active == FooterTab.CART) 1f else dim
    footerProfile.alpha = if (active == FooterTab.PROFILE) 1f else dim
}

const val EXTRA_PRODUCT_ID = "extra_product_id"

fun openProduct(activity: Activity, productId: Long) {
    activity.startActivity(
        Intent(activity, ItemActivity::class.java).putExtra(EXTRA_PRODUCT_ID, productId)
    )
}
