package com.northfield.softmix.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.northfield.softmix.R
import com.northfield.softmix.data.preferences.ThemeMode
import com.northfield.softmix.domain.BidPackageTier
import com.northfield.softmix.domain.DeliveryMethod
import com.northfield.softmix.domain.SurfaceType

@Composable
fun surfaceLabel(surface: SurfaceType): String = when (surface) {
    SurfaceType.VINYL_SIDING -> stringResource(R.string.surface_vinyl)
    SurfaceType.STUCCO -> stringResource(R.string.surface_stucco)
    SurfaceType.SHINGLE_ROOF -> stringResource(R.string.surface_roof)
    SurfaceType.CONCRETE -> stringResource(R.string.surface_concrete)
    SurfaceType.WOOD_DECK -> stringResource(R.string.surface_wood)
    SurfaceType.BRICK_MASONRY -> stringResource(R.string.surface_brick)
}

@Composable
fun deliveryMethodLabel(method: DeliveryMethod): String = when (method) {
    DeliveryMethod.PROPORTIONER_VALVE -> stringResource(R.string.mode_proportioner)
    DeliveryMethod.BATCH_TANK -> stringResource(R.string.mode_batch_tank)
    DeliveryMethod.DOWNSTREAM_INJECTOR -> stringResource(R.string.mode_downstream)
}

@Composable
fun tierLabel(tier: BidPackageTier): String = when (tier) {
    BidPackageTier.GOOD -> stringResource(R.string.tier_good)
    BidPackageTier.BETTER -> stringResource(R.string.tier_better)
    BidPackageTier.BEST -> stringResource(R.string.tier_best)
}

@Composable
fun themeModeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
    ThemeMode.LIGHT -> stringResource(R.string.theme_light)
    ThemeMode.DARK -> stringResource(R.string.theme_dark)
}
