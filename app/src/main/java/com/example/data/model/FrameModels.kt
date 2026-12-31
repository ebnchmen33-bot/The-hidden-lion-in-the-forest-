package com.example.data.model

import androidx.compose.runtime.Immutable

enum class FrameCategory(val key: String, val label: String) {
    ANIMATED_3D("animated", "متحركة 3D (24)"),
    COLORABLE("colorable", "تتلوّن (24)"),
    CLASSIC("classic", "عادية (54)")
}

enum class AnimEffect {
    SAKURA,
    INFERNO_FLAME,
    BLUE_FLAME,
    PURPLE_FLAME,
    LIGHTNING,
    GALAXY,
    ANGEL_HALO,
    DEMON_HORNS,
    SNOWFALL,
    EMERALD_WIND,
    METEOR,
    HEART_PULSE,
    WATER_WAVE,
    GOLDEN_CROWN,
    BLOOD_MOON,
    CYBER_MATRIX,
    BUTTERFLY,
    AUTUMN_LEAVES,
    SONIC_RIPPLE,
    DRAGON_AURA,
    PRISMA,
    POISON_BUBBLES,
    STARLIGHT_CROWN,
    VOID_PORTAL
}

enum class ColorableStyle {
    DOUBLE_RING,
    DASHED_RING,
    DOTTED_RING,
    NEON_GLOW,
    DIAMOND_POINTS,
    HEXAGON,
    OCTAGON,
    COMIC_INK,
    GEARS,
    SHIELD_CREST,
    SUN_RAYS,
    WAVE_RING,
    CORNER_BRACKETS,
    TRIANGLES,
    DOUBLE_ARC,
    LAUREL,
    SIMPLE_CROWN,
    RIBBON_BAND,
    PIXEL_BLOCKS,
    STAR_RING,
    GRADIENT_FADE,
    OFFSET_SHADOW,
    SPEED_LINES,
    CHAIN_LINK
}

@Immutable
data class AvatarFrameItem(
    val id: String,
    val name: String,
    val category: FrameCategory,
    val primaryHex: String = "#9333EA",
    val secondaryHex: String = "#EC4899",
    val animEffect: AnimEffect? = null,
    val colorableStyle: ColorableStyle? = null,
    val classicThickness: Float = 4f,
    val classicHasDouble: Boolean = false,
    val classicHasGlow: Boolean = false,
    val classicIsDashed: Boolean = false,
    val classicIsHex: Boolean = false,
    val classicIsDiamond: Boolean = false
)

@Immutable
data class BannerPreset(
    val id: String,
    val title: String,
    val url: String = "",
    val startHex: String = "#1E1B4B",
    val endHex: String = "#9333EA"
)

val FRAME_COLOR_PALETTE: List<Pair<String, String>> = listOf(
    "#9333EA" to "بنفسجي",
    "#FFFFFF" to "أبيض",
    "#EF4444" to "أحمر",
    "#F59E0B" to "ذهبي",
    "#10B981" to "زمردي",
    "#0EA5E9" to "سماوي",
    "#3B82F6" to "أزرق",
    "#EC4899" to "وردي",
    "#F97316" to "برتقالي",
    "#14B8A6" to "تركواز",
    "#84CC16" to "ليموني",
    "#EAB308" to "أصفر",
    "#8B5CF6" to "أرجواني",
    "#F43F5E" to "قرمزي",
    "#94A3B8" to "فضي",
    "#06B6D4" to "سيان"
)

val PROFILE_TITLES: List<String> = listOf(
    "قارئ THLIF",
    "ملك الظلال",
    "صياد المانهوا",
    "أوتاكو أسطوري",
    "ناقد الفصول",
    "بطل الشونين",
    "فارس السينين",
    "سيد الحبر 2D",
    "جامع المجلدات",
    "حارس المجتمع",
    "صانع النظريات",
    "مدمن الويب تون"
)

val DEFAULT_BANNER_PRESETS: List<BannerPreset> = listOf(
    BannerPreset("preset_city", "مدينة المانجا 2D", startHex = "#0B0C12", endHex = "#9333EA"),
    BannerPreset("preset_sakura", "غروب الكرز", startHex = "#3B0764", endHex = "#EC4899"),
    BannerPreset("preset_inferno", "بركان الشونين", startHex = "#450A0A", endHex = "#F97316"),
    BannerPreset("preset_ocean", "أعماق المحيط", startHex = "#082F49", endHex = "#0EA5E9"),
    BannerPreset("preset_emerald", "غابة الرياح", startHex = "#022C22", endHex = "#10B981"),
    BannerPreset("preset_gold", "عرش الملوك", startHex = "#422006", endHex = "#F59E0B"),
    BannerPreset("preset_noir", "حبر أبيض وأسود", startHex = "#090A0F", endHex = "#475569"),
    BannerPreset("preset_cyber", "سايبر نيون", startHex = "#172554", endHex = "#06B6D4")
)

object AvatarFramesCatalog {

    // 24 Animated 3D Overflowing Frames (> 20)
    val animatedFrames: List<AvatarFrameItem> = listOf(
        AvatarFrameItem("anim_sakura", "أزهار الكرز 3D", FrameCategory.ANIMATED_3D, "#F9A8D4", "#EC4899", animEffect = AnimEffect.SAKURA),
        AvatarFrameItem("anim_inferno", "لهب الجحيم", FrameCategory.ANIMATED_3D, "#F97316", "#EF4444", animEffect = AnimEffect.INFERNO_FLAME),
        AvatarFrameItem("anim_blue_flame", "نار زرقاء ملعونة", FrameCategory.ANIMATED_3D, "#38BDF8", "#1D4ED8", animEffect = AnimEffect.BLUE_FLAME),
        AvatarFrameItem("anim_purple_flame", "لهب الظل الملكي", FrameCategory.ANIMATED_3D, "#A855F7", "#581C87", animEffect = AnimEffect.PURPLE_FLAME),
        AvatarFrameItem("anim_lightning", "صاعقة البرق 3D", FrameCategory.ANIMATED_3D, "#FACC15", "#38BDF8", animEffect = AnimEffect.LIGHTNING),
        AvatarFrameItem("anim_galaxy", "المجرة الدوّارة", FrameCategory.ANIMATED_3D, "#818CF8", "#EC4899", animEffect = AnimEffect.GALAXY),
        AvatarFrameItem("anim_angel_halo", "هالة الملاك", FrameCategory.ANIMATED_3D, "#FDE047", "#FFFFFF", animEffect = AnimEffect.ANGEL_HALO),
        AvatarFrameItem("anim_demon_horns", "قرون الشيطان", FrameCategory.ANIMATED_3D, "#EF4444", "#7F1D1D", animEffect = AnimEffect.DEMON_HORNS),
        AvatarFrameItem("anim_snowfall", "عاصفة الثلج", FrameCategory.ANIMATED_3D, "#E0F2FE", "#38BDF8", animEffect = AnimEffect.SNOWFALL),
        AvatarFrameItem("anim_emerald_wind", "دوّامة الرياح", FrameCategory.ANIMATED_3D, "#34D399", "#059669", animEffect = AnimEffect.EMERALD_WIND),
        AvatarFrameItem("anim_meteor", "زخّة الشهب", FrameCategory.ANIMATED_3D, "#FBBF24", "#FFFFFF", animEffect = AnimEffect.METEOR),
        AvatarFrameItem("anim_heart_pulse", "نبض القلوب", FrameCategory.ANIMATED_3D, "#FB7185", "#EC4899", animEffect = AnimEffect.HEART_PULSE),
        AvatarFrameItem("anim_water_wave", "أمواج المحيط", FrameCategory.ANIMATED_3D, "#0EA5E9", "#67E8F9", animEffect = AnimEffect.WATER_WAVE),
        AvatarFrameItem("anim_golden_crown", "التاج الملكي 3D", FrameCategory.ANIMATED_3D, "#F59E0B", "#FEF08A", animEffect = AnimEffect.GOLDEN_CROWN),
        AvatarFrameItem("anim_blood_moon", "القمر الدموي", FrameCategory.ANIMATED_3D, "#DC2626", "#450A0A", animEffect = AnimEffect.BLOOD_MOON),
        AvatarFrameItem("anim_cyber_matrix", "ماتريكس سايبر", FrameCategory.ANIMATED_3D, "#22D3EE", "#10B981", animEffect = AnimEffect.CYBER_MATRIX),
        AvatarFrameItem("anim_butterfly", "فراشات مضيئة", FrameCategory.ANIMATED_3D, "#67E8F9", "#F472B6", animEffect = AnimEffect.BUTTERFLY),
        AvatarFrameItem("anim_autumn_leaves", "أوراق الخريف", FrameCategory.ANIMATED_3D, "#F97316", "#B45309", animEffect = AnimEffect.AUTUMN_LEAVES),
        AvatarFrameItem("anim_sonic_ripple", "موجة الصدمة 3D", FrameCategory.ANIMATED_3D, "#A78BFA", "#38BDF8", animEffect = AnimEffect.SONIC_RIPPLE),
        AvatarFrameItem("anim_dragon_aura", "هالة التنين الذهبية", FrameCategory.ANIMATED_3D, "#FACC15", "#F97316", animEffect = AnimEffect.DRAGON_AURA),
        AvatarFrameItem("anim_prisma", "المنشور القزحي", FrameCategory.ANIMATED_3D, "#EC4899", "#06B6D4", animEffect = AnimEffect.PRISMA),
        AvatarFrameItem("anim_poison_bubbles", "فقاعات السم", FrameCategory.ANIMATED_3D, "#84CC16", "#A855F7", animEffect = AnimEffect.POISON_BUBBLES),
        AvatarFrameItem("anim_starlight_crown", "تاج النجوم", FrameCategory.ANIMATED_3D, "#FEF08A", "#9333EA", animEffect = AnimEffect.STARLIGHT_CROWN),
        AvatarFrameItem("anim_void_portal", "بوابة الفراغ", FrameCategory.ANIMATED_3D, "#7C3AED", "#0F172A", animEffect = AnimEffect.VOID_PORTAL)
    )

    // 24 Colorable Frames (> 20) — tint dynamically with user's chosen hex color
    val colorableFrames: List<AvatarFrameItem> = listOf(
        AvatarFrameItem("col_double", "حلقة مزدوجة", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.DOUBLE_RING),
        AvatarFrameItem("col_dashed", "حواف متقطعة", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.DASHED_RING),
        AvatarFrameItem("col_dotted", "لؤلؤ منقط", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.DOTTED_RING),
        AvatarFrameItem("col_neon", "توهّج نيون", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.NEON_GLOW),
        AvatarFrameItem("col_diamond", "نقاط ماسية", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.DIAMOND_POINTS),
        AvatarFrameItem("col_hex", "إطار سداسي", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.HEXAGON),
        AvatarFrameItem("col_oct", "إطار مثمن", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.OCTAGON),
        AvatarFrameItem("col_ink", "حبر كوميكس 2D", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.COMIC_INK),
        AvatarFrameItem("col_gears", "تروس ميكانيكية", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.GEARS),
        AvatarFrameItem("col_shield", "شعار الدرع", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.SHIELD_CREST),
        AvatarFrameItem("col_rays", "أشعة الشمس", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.SUN_RAYS),
        AvatarFrameItem("col_wave", "موجي ناعم", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.WAVE_RING),
        AvatarFrameItem("col_corners", "زوايا تقنية", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.CORNER_BRACKETS),
        AvatarFrameItem("col_triangles", "تاج المثلثات", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.TRIANGLES),
        AvatarFrameItem("col_arcs", "أقواس مزدوجة", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.DOUBLE_ARC),
        AvatarFrameItem("col_laurel", "إكليل الغار", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.LAUREL),
        AvatarFrameItem("col_crown", "تاج بسيط", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.SIMPLE_CROWN),
        AvatarFrameItem("col_ribbon", "شريط البطل", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.RIBBON_BAND),
        AvatarFrameItem("col_pixels", "مكعبات بكسل", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.PIXEL_BLOCKS),
        AvatarFrameItem("col_stars", "حلقة النجوم", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.STAR_RING),
        AvatarFrameItem("col_gradient", "تدرّج ناعم", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.GRADIENT_FADE),
        AvatarFrameItem("col_shadow", "ظل مزدوج 2D", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.OFFSET_SHADOW),
        AvatarFrameItem("col_speed", "خطوط السرعة", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.SPEED_LINES),
        AvatarFrameItem("col_chain", "سلسلة مترابطة", FrameCategory.COLORABLE, colorableStyle = ColorableStyle.CHAIN_LINK)
    )

    private fun classic(
        id: String,
        name: String,
        primaryHex: String,
        secondaryHex: String,
        thickness: Float = 4f,
        hasDouble: Boolean = false,
        hasGlow: Boolean = false,
        classicIsDashed: Boolean = false,
        classicIsHex: Boolean = false,
        classicIsDiamond: Boolean = false
    ) = AvatarFrameItem(
        id = id,
        name = name,
        category = FrameCategory.CLASSIC,
        primaryHex = primaryHex,
        secondaryHex = secondaryHex,
        classicThickness = thickness,
        classicHasDouble = hasDouble,
        classicHasGlow = hasGlow,
        classicIsDashed = classicIsDashed,
        classicIsHex = classicIsHex,
        classicIsDiamond = classicIsDiamond
    )

    // 54 Classic Static Frames (> 50)
    val classicFrames: List<AvatarFrameItem> = listOf(
        classic("cls_01", "كلاسيكي أبيض", "#FFFFFF", "#CBD5E1", 4f),
        classic("cls_02", "حبر أسود", "#111827", "#374151", 5f),
        classic("cls_03", "رمادي معدني", "#94A3B8", "#475569", 4f),
        classic("cls_04", "فضي لامع", "#E2E8F0", "#64748B", 4.5f, true),
        classic("cls_05", "ذهبي نقي", "#F59E0B", "#FEF08A", 5f, true, true),
        classic("cls_06", "برونزي قديم", "#B45309", "#F59E0B", 4.5f, true),
        classic("cls_07", "نحاسي دافئ", "#D97706", "#78350F", 4f),
        classic("cls_08", "بلاتيني", "#F1F5F9", "#94A3B8", 5f, true, true),
        classic("cls_09", "قرمزي ملكي", "#DC2626", "#991B1B", 4.5f, true),
        classic("cls_10", "أحمر مانجا", "#EF4444", "#FCA5A5", 4f),
        classic("cls_11", "ياقوت داكن", "#9F1239", "#FB7185", 5f, true),
        classic("cls_12", "مرجاني", "#FB7185", "#FDBA74", 4f),
        classic("cls_13", "برتقالي شونين", "#F97316", "#FDE047", 4.5f),
        classic("cls_14", "كهرمان", "#D97706", "#FCD34D", 4f, classicIsDashed = true),
        classic("cls_15", "عسلي", "#F59E0B", "#92400E", 4f),
        classic("cls_16", "ليموني حي", "#84CC16", "#D9F99D", 4f),
        classic("cls_17", "أخضر زمردي", "#10B981", "#6EE7B7", 4.5f, true),
        classic("cls_18", "غابة عميقة", "#065F46", "#34D399", 5f),
        classic("cls_19", "نعناعي", "#2DD4BF", "#99F6E4", 3.5f),
        classic("cls_20", "فيروزي", "#14B8A6", "#0F766E", 4.5f, true),
        classic("cls_21", "سيان ساطع", "#06B6D4", "#A5F3FC", 4f, hasGlow = true),
        classic("cls_22", "سماوي جليدي", "#38BDF8", "#E0F2FE", 4f),
        classic("cls_23", "محيط أزرق", "#0284C7", "#7DD3FC", 5f, true),
        classic("cls_24", "أزرق ملكي", "#2563EB", "#93C5FD", 4.5f),
        classic("cls_25", "كحلي ليلي", "#1E3A8A", "#60A5FA", 5f, true),
        classic("cls_26", "نيلي عميق", "#4F46E5", "#A5B4FC", 4.5f),
        classic("cls_27", "بنفسجي THLIF", "#9333EA", "#C084FC", 5f, true, true),
        classic("cls_28", "أرجواني ناعم", "#A855F7", "#E9D5FF", 4f),
        classic("cls_29", "خوخي ملكي", "#7E22CE", "#F472B6", 5f, true),
        classic("cls_30", "وردي ساكورا", "#EC4899", "#FBCFE8", 4f),
        classic("cls_31", "فوشيا جريء", "#D946EF", "#F0ABFC", 4.5f, hasGlow = true),
        classic("cls_32", "لافندر", "#C4B5FD", "#8B5CF6", 3.5f),
        classic("cls_33", "باستيل خوخ", "#FDBA74", "#FED7AA", 4f),
        classic("cls_34", "باستيل سما", "#BAE6FD", "#7DD3FC", 4f),
        classic("cls_35", "باستيل وردي", "#FBCFE8", "#F9A8D4", 4f),
        classic("cls_36", "باستيل نعناع", "#A7F3D0", "#6EE7B7", 4f),
        classic("cls_37", "غروب نار", "#EA580C", "#DB2777", 5f, true),
        classic("cls_38", "شفق قطبي", "#10B981", "#6366F1", 5f, true),
        classic("cls_39", "موجة فيبور", "#06B6D4", "#EC4899", 4.5f, hasGlow = true),
        classic("cls_40", "سداسي فولاذي", "#64748B", "#E2E8F0", 4.5f, classicIsHex = true),
        classic("cls_41", "سداسي ذهبي", "#F59E0B", "#92400E", 5f, classicIsHex = true),
        classic("cls_42", "سداسي بنفسجي", "#9333EA", "#38BDF8", 5f, classicIsHex = true),
        classic("cls_43", "سداسي أحمر", "#EF4444", "#111827", 5f, classicIsHex = true),
        classic("cls_44", "ماسي جليدي", "#38BDF8", "#FFFFFF", 4.5f, classicIsDiamond = true),
        classic("cls_45", "ماسي ذهبي", "#FBBF24", "#FEF08A", 4.5f, classicIsDiamond = true),
        classic("cls_46", "ماسي وردي", "#F472B6", "#FFFFFF", 4.5f, classicIsDiamond = true),
        classic("cls_47", "متقطع نيون", "#22D3EE", "#A855F7", 4f, classicIsDashed = true),
        classic("cls_48", "متقطع ذهبي", "#F59E0B", "#FFFFFF", 4f, classicIsDashed = true),
        classic("cls_49", "متقطع أحمر", "#EF4444", "#FDE047", 4f, classicIsDashed = true),
        classic("cls_50", "حبر + ذهبي", "#0F172A", "#F59E0B", 5.5f, true),
        classic("cls_51", "حبر + أبيض", "#0F172A", "#FFFFFF", 5.5f, true),
        classic("cls_52", "تباين أخضر", "#052E16", "#4ADE80", 5f, true),
        classic("cls_53", "ظل الكروم", "#E5E7EB", "#1F2937", 4.5f, true),
        classic("cls_54", "نوار قاتم", "#334155", "#090A0F", 5f, true)
    )

    val allFrames: List<AvatarFrameItem> = animatedFrames + colorableFrames + classicFrames

    fun findById(id: String): AvatarFrameItem? = allFrames.firstOrNull { it.id == id }
}
