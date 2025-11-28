package com.second.hand.navigation

import androidx.annotation.DrawableRes
import androidx.navigation3.runtime.NavKey
import com.second.hand.R
import com.second.hand.routes.MainRoutes

/**
 * 顶级导航目的地
 *
 * @param titleTextId 标题文本资源ID
 * @param selectResId 选中动画资源ID
 * @param unSelectResId 未选中动画资源ID
 * @param route 路由地址
 *
 */
enum class TopLevelDestination(
    val titleTextId: String,
    @param:DrawableRes val selectResId: Int,
    @param:DrawableRes val unSelectResId: Int,
    val route: NavKey
) {
    HOME(
        titleTextId = "首页",
        selectResId = R.drawable.ic_tab_select1,
        unSelectResId = R.drawable.ic_tab_un_select1,
        route = MainRoutes.HomeScreen
    ),
    EXPRESS(
        titleTextId = "快递查询",
        selectResId = R.drawable.ic_tab_select2,
        unSelectResId = R.drawable.ic_tab_un_select2,
        route = MainRoutes.ExpressScreen
    ),
    CONSULTING(
        titleTextId = "交易咨询",
        selectResId = R.drawable.ic_tab_select3,
        unSelectResId = R.drawable.ic_tab_un_select3,
        route = MainRoutes.ConsultingScreen
    ),
    MIN(
        titleTextId = "记账",
        selectResId = R.drawable.ic_tab_select4,
        unSelectResId = R.drawable.ic_tab_un_select4,
        route = MainRoutes.MineScreen
    ),
    CENTER(
        titleTextId = "个人中心",
        selectResId = 0,
        unSelectResId = 0,
        route = MainRoutes.PersonalCenterScreen
    ),

}