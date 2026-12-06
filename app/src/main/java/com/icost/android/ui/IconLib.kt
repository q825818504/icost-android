package com.icost.android.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 图标库：把 iCost（iOS）内的 imageName 键（如 icon_28 / food_17 / digital_6 / health_7）
 * 映射到 Material Symbols 线性图标。
 *
 * 原版把「彩色图标 / 无限图标」作为 PRO 卖点；本移植版全部开放，无任何解锁条件。
 */
object IconLib {

    data class IconOption(val key: String, val label: String, val icon: ImageVector, val group: String)

    /** 供图标选择器使用的目录（分组与 iCost 的 iconTypes.plist 分组一致） */
    val catalog: List<IconOption> by lazy {
        buildList {
            fun add(g: String, key: String, label: String, ic: ImageVector) = add(IconOption(key, label, ic, g))

            add("餐饮", "food_rice", "米饭", Icons.Outlined.Restaurant)
            add("餐饮", "food_noodle", "面条", Icons.Outlined.RamenDining)
            add("餐饮", "food_burger", "汉堡", Icons.Outlined.LunchDining)
            add("餐饮", "food_fries", "薯条", Icons.Outlined.Fastfood)
            add("餐饮", "food_coffee", "咖啡", Icons.Outlined.LocalCafe)
            add("餐饮", "food_drink", "饮品", Icons.Outlined.LocalDrink)
            add("餐饮", "food_beer", "酒水", Icons.Outlined.SportsBar)
            add("餐饮", "food_cake", "甜点", Icons.Outlined.Cake)
            add("餐饮", "food_ice", "冰淇淋", Icons.Outlined.Icecream)
            add("餐饮", "food_pizza", "披萨", Icons.Outlined.LocalPizza)
            add("餐饮", "food_breakfast", "早餐", Icons.Outlined.BreakfastDining)
            add("餐饮", "food_dinner", "晚餐", Icons.Outlined.DinnerDining)
            add("餐饮", "food_soup", "汤品", Icons.Outlined.SoupKitchen)
            add("餐饮", "food_meal", "套餐", Icons.Outlined.SetMeal)
            add("餐饮", "food_egg", "蛋类", Icons.Outlined.Egg)
            add("餐饮", "food_snack", "零食", Icons.Outlined.Tapas)

            add("购物", "shop_bag", "购物袋", Icons.Outlined.ShoppingBag)
            add("购物", "shop_cart", "购物车", Icons.Outlined.ShoppingCart)
            add("购物", "shop_store", "商店", Icons.Outlined.Storefront)
            add("购物", "shop_mall", "商场", Icons.Outlined.LocalMall)
            add("购物", "shop_grocery", "超市", Icons.Outlined.LocalGroceryStore)
            add("购物", "shop_online", "网购", Icons.Outlined.LocalConvenienceStore)

            add("日常", "daily_clean", "清洁", Icons.Outlined.CleaningServices)
            add("日常", "daily_laundry", "洗衣", Icons.Outlined.LocalLaundryService)
            add("日常", "daily_water", "水费", Icons.Outlined.WaterDrop)
            add("日常", "daily_power", "电费", Icons.Outlined.ElectricalServices)
            add("日常", "daily_gas", "燃气", Icons.Outlined.LocalFireDepartment)
            add("日常", "daily_bulb", "日用", Icons.Outlined.Lightbulb)
            add("日常", "daily_wifi", "网络", Icons.Outlined.Wifi)
            add("日常", "daily_phone", "话费", Icons.Outlined.PhoneAndroid)
            add("日常", "daily_soap", "洗护", Icons.Outlined.Soap)
            add("日常", "daily_iron", "家务", Icons.Outlined.Iron)
            add("日常", "daily_plumb", "维修", Icons.Outlined.Plumbing)

            add("居家", "house_home", "住房", Icons.Outlined.Home)
            add("居家", "house_bed", "卧室", Icons.Outlined.Bed)
            add("居家", "house_chair", "家具", Icons.Outlined.Chair)
            add("居家", "house_kitchen", "厨房", Icons.Outlined.Kitchen)
            add("居家", "house_bath", "卫浴", Icons.Outlined.Bathtub)
            add("居家", "house_tv", "家电", Icons.Outlined.Tv)
            add("居家", "house_ac", "空调", Icons.Outlined.AcUnit)
            add("居家", "house_garden", "花园", Icons.Outlined.Yard)
            add("居家", "house_build", "家装", Icons.Outlined.Handyman)
            add("居家", "house_plant", "绿植", Icons.Outlined.LocalFlorist)
            add("居家", "house_building", "公寓", Icons.Outlined.Apartment)

            add("服饰", "cloth_shirt", "上衣", Icons.Outlined.Checkroom)
            add("服饰", "cloth_watch", "手表", Icons.Outlined.Watch)
            add("服饰", "cloth_jewel", "首饰", Icons.Outlined.Diamond)
            add("服饰", "cloth_bag", "箱包", Icons.Outlined.Backpack)
            add("服饰", "cloth_shoe", "鞋靴", Icons.Outlined.Dry)
            add("服饰", "cloth_style", "穿搭", Icons.Outlined.Style)

            add("美妆", "beauty_face", "护肤", Icons.Outlined.Face)
            add("美妆", "beauty_brush", "彩妆", Icons.Outlined.Brush)
            add("美妆", "beauty_color", "美甲", Icons.Outlined.Colorize)
            add("美妆", "beauty_spa", "美容", Icons.Outlined.Spa)
            add("美妆", "beauty_hair", "美发", Icons.Outlined.ContentCut)
            add("美妆", "beauty_care", "护理", Icons.Outlined.AutoAwesome)

            add("数码", "digital_phone", "手机", Icons.Outlined.PhoneIphone)
            add("数码", "digital_pc", "电脑", Icons.Outlined.Laptop)
            add("数码", "digital_audio", "耳机", Icons.Outlined.Headphones)
            add("数码", "digital_keyboard", "外设", Icons.Outlined.Keyboard)
            add("数码", "digital_camera", "相机", Icons.Outlined.CameraAlt)
            add("数码", "digital_game", "游戏", Icons.Outlined.SportsEsports)
            add("数码", "digital_watch", "智能穿戴", Icons.Outlined.Watch)
            add("数码", "digital_memory", "存储", Icons.Outlined.SdCard)
            add("数码", "digital_speaker", "音箱", Icons.Outlined.Speaker)
            add("数码", "digital_print", "打印", Icons.Outlined.Print)

            add("财务", "finance_money", "收入", Icons.Outlined.Paid)
            add("财务", "finance_pay", "支出", Icons.Outlined.Payments)
            add("财务", "finance_bank", "银行", Icons.Outlined.AccountBalance)
            add("财务", "finance_card", "信用卡", Icons.Outlined.CreditCard)
            add("财务", "finance_save", "储蓄", Icons.Outlined.Savings)
            add("财务", "finance_invest", "投资", Icons.Outlined.TrendingUp)
            add("财务", "finance_loan", "贷款", Icons.Outlined.RequestQuote)
            add("财务", "finance_bill", "账单", Icons.Outlined.Receipt)
            add("财务", "finance_calc", "计算", Icons.Outlined.Calculate)
            add("财务", "finance_wallet", "钱包", Icons.Outlined.AccountBalanceWallet)

            add("医疗", "health_hospital", "门诊", Icons.Outlined.LocalHospital)
            add("医疗", "health_medicine", "药品", Icons.Outlined.Medication)
            add("医疗", "health_vaccine", "疫苗", Icons.Outlined.Vaccines)
            add("医疗", "health_check", "体检", Icons.Outlined.MonitorHeart)
            add("医疗", "health_heal", "治疗", Icons.Outlined.Healing)
            add("医疗", "health_service", "医疗", Icons.Outlined.MedicalServices)
            add("医疗", "health_blood", "献血", Icons.Outlined.Bloodtype)
            add("医疗", "health_sick", "生病", Icons.Outlined.Sick)
            add("医疗", "health_mask", "防护", Icons.Outlined.Masks)
            add("医疗", "health_emergency", "急诊", Icons.Outlined.Emergency)
            add("医疗", "health_insurance", "保险", Icons.Outlined.HealthAndSafety)

            add("交通", "traffic_car", "汽车", Icons.Outlined.DirectionsCar)
            add("交通", "traffic_bus", "公交", Icons.Outlined.DirectionsBus)
            add("交通", "traffic_subway", "地铁", Icons.Outlined.DirectionsSubway)
            add("交通", "traffic_train", "火车", Icons.Outlined.Train)
            add("交通", "traffic_flight", "飞机", Icons.Outlined.Flight)
            add("交通", "traffic_taxi", "打车", Icons.Outlined.LocalTaxi)
            add("交通", "traffic_bike", "骑行", Icons.Outlined.DirectionsBike)
            add("交通", "traffic_walk", "步行", Icons.Outlined.DirectionsWalk)
            add("交通", "traffic_fuel", "加油", Icons.Outlined.LocalGasStation)
            add("交通", "traffic_park", "停车", Icons.Outlined.LocalParking)
            add("交通", "traffic_charge", "充电", Icons.Outlined.EvStation)
            add("交通", "traffic_repair", "车险", Icons.Outlined.CarRepair)

            add("运动", "sport_gym", "健身", Icons.Outlined.FitnessCenter)
            add("运动", "sport_run", "跑步", Icons.Outlined.DirectionsRun)
            add("运动", "sport_ball", "球类", Icons.Outlined.SportsBasketball)
            add("运动", "sport_soccer", "足球", Icons.Outlined.SportsSoccer)
            add("运动", "sport_tennis", "网球", Icons.Outlined.SportsTennis)
            add("运动", "sport_swim", "游泳", Icons.Outlined.Pool)
            add("运动", "sport_yoga", "瑜伽", Icons.Outlined.SelfImprovement)
            add("运动", "sport_hike", "登山", Icons.Outlined.Hiking)
            add("运动", "sport_ski", "滑雪", Icons.Outlined.DownhillSkiing)
            add("运动", "sport_surf", "冲浪", Icons.Outlined.Surfing)

            add("娱乐", "fun_movie", "电影", Icons.Outlined.Movie)
            add("娱乐", "fun_music", "音乐", Icons.Outlined.MusicNote)
            add("娱乐", "fun_game", "游戏", Icons.Outlined.VideogameAsset)
            add("娱乐", "fun_ktv", "KTV", Icons.Outlined.Mic)
            add("娱乐", "fun_party", "聚会", Icons.Outlined.Celebration)
            add("娱乐", "fun_ticket", "票务", Icons.Outlined.ConfirmationNumber)
            add("娱乐", "fun_show", "演出", Icons.Outlined.Theaters)
            add("娱乐", "fun_night", "夜生活", Icons.Outlined.Nightlife)

            add("办公", "work_case", "工作", Icons.Outlined.Work)
            add("办公", "work_doc", "文档", Icons.Outlined.Description)
            add("办公", "work_note", "笔记", Icons.Outlined.EditNote)
            add("办公", "work_folder", "资料", Icons.Outlined.Folder)
            add("办公", "work_badge", "工牌", Icons.Outlined.Badge)
            add("办公", "work_assign", "任务", Icons.Outlined.Assignment)
            add("办公", "work_brief", "商务", Icons.Outlined.BusinessCenter)

            add("校园", "school_edu", "学费", Icons.Outlined.School)
            add("校园", "school_book", "书籍", Icons.Outlined.MenuBook)
            add("校园", "school_read", "阅读", Icons.Outlined.AutoStories)
            add("校园", "school_lib", "图书馆", Icons.Outlined.LocalLibrary)
            add("校园", "school_science", "实验", Icons.Outlined.Science)
            add("校园", "school_history", "文化", Icons.Outlined.HistoryEdu)
            add("校园", "school_lang", "语言", Icons.Outlined.Translate)

            add("旅游", "travel_hotel", "酒店", Icons.Outlined.Hotel)
            add("旅游", "travel_bag", "行李", Icons.Outlined.Luggage)
            add("旅游", "travel_beach", "海边", Icons.Outlined.BeachAccess)
            add("旅游", "travel_map", "地图", Icons.Outlined.Map)
            add("旅游", "travel_place", "景点", Icons.Outlined.Place)
            add("旅游", "travel_tour", "跟团", Icons.Outlined.Tour)
            add("旅游", "travel_explore", "探索", Icons.Outlined.TravelExplore)
            add("旅游", "travel_takeoff", "出行", Icons.Outlined.FlightTakeoff)

            add("家庭", "family_child", "育儿", Icons.Outlined.ChildCare)
            add("家庭", "family_baby", "宝宝", Icons.Outlined.ChildFriendly)
            add("家庭", "family_pregnant", "孕产", Icons.Outlined.PregnantWoman)
            add("家庭", "family_toy", "玩具", Icons.Outlined.SmartToy)
            add("家庭", "family_stroller", "推车", Icons.Outlined.Stroller)
            add("家庭", "family_groups", "家庭", Icons.Outlined.Groups)
            add("家庭", "family_love", "爱心", Icons.Outlined.Favorite)

            add("宠物", "pet_paw", "宠物", Icons.Outlined.Pets)
            add("宠物", "pet_food", "宠物粮", Icons.Outlined.CrueltyFree)
            add("宠物", "pet_nature", "宠物用品", Icons.Outlined.EmojiNature)
            add("宠物", "pet_bug", "驱虫", Icons.Outlined.BugReport)
            add("宠物", "pet_forest", "遛宠", Icons.Outlined.Forest)

            add("人情", "social_gift", "礼物", Icons.Outlined.CardGiftcard)
            add("人情", "social_redpacket", "红包", Icons.Outlined.Redeem)
            add("人情", "social_wedding", "婚礼", Icons.Outlined.Celebration)
            add("人情", "social_hand", "互助", Icons.Outlined.Handshake)
            add("人情", "social_volunteer", "公益", Icons.Outlined.VolunteerActivism)

            add("品牌", "brand_shop", "品牌商店", Icons.Outlined.Store)
            add("品牌", "brand_coffee", "咖啡品牌", Icons.Outlined.LocalCafe)
            add("品牌", "brand_food", "快餐品牌", Icons.Outlined.Fastfood)
            add("品牌", "brand_online", "电商品牌", Icons.Outlined.ShoppingBasket)

            add("其他", "other_more", "其他", Icons.Outlined.Category)
            add("其他", "other_star", "收藏", Icons.Outlined.Star)
            add("其他", "other_flag", "标记", Icons.Outlined.Flag)
            add("其他", "other_label", "标签", Icons.Outlined.LocalOffer)
            add("其他", "other_bookmark", "书签", Icons.Outlined.Bookmark)
        }
    }

    val groups: List<String> get() = catalog.map { it.group }.distinct()

    /** 核心映射：iCost 原始 imageName -> 线性图标 */
    fun forKey(key: String): ImageVector {
        explicit[key]?.let { return it }
        val k = key.lowercase()
        // 前缀 + 关键词兜底
        return when {
            k.startsWith("food") || k.startsWith("icon_1") && k in foodIcons -> Icons.Outlined.Restaurant
            k.startsWith("shop") -> Icons.Outlined.ShoppingBag
            k.startsWith("daily") -> Icons.Outlined.Lightbulb
            k.startsWith("digital") -> Icons.Outlined.PhoneIphone
            k.startsWith("finance") -> Icons.Outlined.AccountBalanceWallet
            k.startsWith("health") -> Icons.Outlined.LocalHospital
            k.startsWith("travel") -> Icons.Outlined.FlightTakeoff
            k.startsWith("decorator") -> Icons.Outlined.Handyman
            k.startsWith("pet") -> Icons.Outlined.Pets
            k.startsWith("baby") -> Icons.Outlined.ChildCare
            k.startsWith("account") -> Icons.Outlined.AccountBalanceWallet
            k.startsWith("income") -> Icons.Outlined.Paid
            keyContains(k, "餐", "饭", "食") -> Icons.Outlined.Restaurant
            keyContains(k, "购物", "买") -> Icons.Outlined.ShoppingBag
            keyContains(k, "交通", "车") -> Icons.Outlined.DirectionsCar
            keyContains(k, "住房", "房租") -> Icons.Outlined.Home
            keyContains(k, "医疗", "药") -> Icons.Outlined.LocalHospital
            keyContains(k, "学习", "书", "教育") -> Icons.Outlined.MenuBook
            keyContains(k, "娱乐") -> Icons.Outlined.Movie
            keyContains(k, "通讯") -> Icons.Outlined.PhoneAndroid
            keyContains(k, "社交", "礼") -> Icons.Outlined.CardGiftcard
            keyContains(k, "运动") -> Icons.Outlined.FitnessCenter
            keyContains(k, "办公", "工作") -> Icons.Outlined.Work
            keyContains(k, "数码", "软件") -> Icons.Outlined.PhoneIphone
            keyContains(k, "服饰", "美妆", "护肤") -> Icons.Outlined.Checkroom
            keyContains(k, "银行") -> Icons.Outlined.AccountBalance
            else -> Icons.Outlined.Category
        }
    }

    private fun keyContains(k: String, vararg parts: String): Boolean = parts.any { k.contains(it) }

    private val foodIcons = setOf("icon_26", "icon_28", "icon_29", "icon_146", "icon_45", "icon_46")

    /** iCost 里出现频率最高的 imageName 精确映射 */
    private val explicit: Map<String, ImageVector> by lazy {
        mapOf(
            // 预设模板（presetCategory.plist）里出现的键
            "餐饮" to Icons.Outlined.Restaurant,
            "购物" to Icons.Outlined.ShoppingBag,
            "服饰" to Icons.Outlined.Checkroom,
            "日用" to Icons.Outlined.Lightbulb,
            "数码" to Icons.Outlined.PhoneIphone,
            "美妆" to Icons.Outlined.Face,
            "护肤" to Icons.Outlined.Spa,
            "住房" to Icons.Outlined.Home,
            "交通" to Icons.Outlined.DirectionsCar,
            "娱乐" to Icons.Outlined.Movie,
            "医疗" to Icons.Outlined.LocalHospital,
            "通讯" to Icons.Outlined.PhoneAndroid,
            "汽车" to Icons.Outlined.DirectionsCar,
            "学习" to Icons.Outlined.MenuBook,
            "办公" to Icons.Outlined.Work,
            "运动" to Icons.Outlined.FitnessCenter,
            "社交" to Icons.Outlined.CardGiftcard,
            "维修" to Icons.Outlined.Handyman,
            "书籍" to Icons.Outlined.MenuBook,
            "教育" to Icons.Outlined.School,
            "家人" to Icons.Outlined.Groups,
            "礼金" to Icons.Outlined.Redeem,
            "礼物" to Icons.Outlined.CardGiftcard,
            "银行" to Icons.Outlined.AccountBalance,
            "房租" to Icons.Outlined.Home,
            "水电费" to Icons.Outlined.WaterDrop,
            "设备" to Icons.Outlined.Devices,
            "进货采购" to Icons.Outlined.LocalShipping,
            "员工薪资" to Icons.Outlined.Groups,
            "交税" to Icons.Outlined.RequestQuote,
            "团费" to Icons.Outlined.Tour,
            "酒店" to Icons.Outlined.Hotel,
            "交通出行" to Icons.Outlined.DirectionsCar,
            "景点门票" to Icons.Outlined.ConfirmationNumber,
            "疫苗" to Icons.Outlined.Vaccines,
            "孕产检" to Icons.Outlined.PregnantWoman,
            "奶粉" to Icons.Outlined.ChildFriendly,
            "辅食" to Icons.Outlined.SetMeal,
            "童装" to Icons.Outlined.Checkroom,
            "玩具" to Icons.Outlined.SmartToy,
            "加油费" to Icons.Outlined.LocalGasStation,
            "停车费" to Icons.Outlined.LocalParking,
            "洗车费" to Icons.Outlined.CarRepair,
            "充电" to Icons.Outlined.EvStation,
            "车险" to Icons.Outlined.HealthAndSafety,
            "车检" to Icons.Outlined.FactCheck,
            "家装建材" to Icons.Outlined.Handyman,
            "家具" to Icons.Outlined.Chair,
            "家电" to Icons.Outlined.Tv,
            "卫浴" to Icons.Outlined.Bathtub,
            "装饰" to Icons.Outlined.LocalFlorist,
            "人工费用" to Icons.Outlined.Construction,
            "主粮" to Icons.Outlined.SetMeal,
            "零食" to Icons.Outlined.Tapas,
            "宠物用品" to Icons.Outlined.EmojiNature,
            "宠物健康" to Icons.Outlined.Healing,
            "宠物玩具" to Icons.Outlined.SmartToy,
            "宠物美容" to Icons.Outlined.Spa,
            "结婚照" to Icons.Outlined.PhotoCamera,
            "婚戒" to Icons.Outlined.Diamond,
            "婚礼" to Icons.Outlined.Celebration,
            "婚宴" to Icons.Outlined.Restaurant,
            "蜜月旅行" to Icons.Outlined.FlightTakeoff,
            "红包" to Icons.Outlined.Redeem,
            "请客" to Icons.Outlined.Restaurant,
            "代付" to Icons.Outlined.Payments,
            "孝敬长辈" to Icons.Outlined.VolunteerActivism,
            "日常" to Icons.Outlined.Lightbulb,
            "三餐" to Icons.Outlined.Restaurant,
            "零食" to Icons.Outlined.Tapas,
            "水果" to Icons.Outlined.LocalFlorist,
            "蔬菜" to Icons.Outlined.Grass,
            "房租" to Icons.Outlined.Home,
            "公交" to Icons.Outlined.DirectionsBus,
            "地铁" to Icons.Outlined.DirectionsSubway,
            "火车" to Icons.Outlined.Train,
            "飞机" to Icons.Outlined.Flight,
            "打车" to Icons.Outlined.LocalTaxi,
            "门诊" to Icons.Outlined.LocalHospital,
            "住院" to Icons.Outlined.Hotel,
            "体检" to Icons.Outlined.MonitorHeart,
            "保险" to Icons.Outlined.HealthAndSafety,
            "应用软件" to Icons.Outlined.Apps,
            // 账户
            "account_cash" to Icons.Outlined.Payments,
            "account_saving" to Icons.Outlined.AccountBalance,
            "account_credit" to Icons.Outlined.CreditCard,
            "account_invest" to Icons.Outlined.TrendingUp,
            "account_debt" to Icons.Outlined.RequestQuote,
            "account_external" to Icons.Outlined.AccountBalanceWallet,
        )
    }

    /** 分类彩色（原版“彩色图标(PRO)”功能，本版默认免费开放） */
    fun colorFor(key: String, fallback: String = "#FF8C42"): String = fallback

    /** emoji 图标的 Unicode 映射（对应 emojiTypes.plist 中的常用项） */
    val emojiMap: Map<String, String> = mapOf(
        "牛角包" to "🥐", "贝果" to "🥯", "面包" to "🍞", "法棍" to "🥖", "椒盐卷饼" to "🥨",
        "奶酪" to "🧀", "蛋" to "🥚", "煎蛋" to "🍳", "黄油" to "🧈", "烙饼" to "🥞",
        "华夫饼" to "🧇", "培根" to "🥓", "肉块" to "🥩", "鸡腿" to "🍗", "米饭" to "🍚",
        "面条" to "🍜", "泡面" to "🍜", "饺子" to "🥟", "包子" to "🥠", "馒头" to "🍞",
        "寿司" to "🍣", "饭团" to "🍙", "汉堡" to "🍔", "薯条" to "🍟", "披萨" to "🍕",
        "热狗" to "🌭", "三明治" to "🥪", "玉米" to "🌽", "沙拉" to "🥗", "爆米花" to "🍿",
        "冰淇淋" to "🍦", "蛋糕" to "🍰", "甜甜圈" to "🍩", "饼干" to "🍪", "巧克力" to "🍫",
        "糖果" to "🍬", "布丁" to "🍮", "蜂蜜" to "🍯", "咖啡" to "☕", "茶" to "🍵",
        "奶茶" to "🧋", "啤酒" to "🍺", "红酒" to "🍷", "鸡尾酒" to "🍸", "果汁" to "🧃",
        "牛奶" to "🥛", "水" to "💧", "苹果" to "🍎", "香蕉" to "🍌", "葡萄" to "🍇",
        "西瓜" to "🍉", "草莓" to "🍓", "柠檬" to "🍋", "桃子" to "🍑", "樱桃" to "🍒",
        "菠萝" to "🍍", "椰子" to "🥥", "牛油果" to "🥑", "番茄" to "🍅", "胡萝卜" to "🥕",
        "手机" to "📱", "电脑" to "💻", "相机" to "📷", "电视" to "📺", "耳机" to "🎧",
        "手表" to "⌚", "键盘" to "⌨️", "打印机" to "🖨️", "电池" to "🔋", "灯泡" to "💡",
        "汽车" to "🚗", "出租车" to "🚕", "公交车" to "🚌", "地铁" to "🚇", "火车" to "🚆",
        "飞机" to "✈️", "自行车" to "🚲", "摩托车" to "🏍️", "轮船" to "🚢", "加油" to "⛽",
        "房子" to "🏠", "公寓" to "🏢", "床" to "🛏️", "椅子" to "🪑", "马桶" to "🚽",
        "浴缸" to "🛁", "沙发" to "🛋️", "门" to "🚪", "窗户" to "🪟", "植物" to "🪴",
        "花" to "🌸", "树" to "🌳", "衣服" to "👕", "裤子" to "👖", "裙子" to "👗",
        "鞋" to "👟", "帽子" to "🧢", "包" to "👜", "眼镜" to "👓", "戒指" to "💍",
        "口红" to "💄", "香水" to "🧴", "药" to "💊", "注射器" to "💉", "医院" to "🏥",
        "医生" to "👨‍⚕️", "口罩" to "😷", "救护车" to "🚑", "书" to "📚", "笔" to "🖊️",
        "笔记本" to "📓", "文件" to "📄", "信封" to "✉️", "日历" to "📅", "时钟" to "⏰",
        "钱" to "💰", "钱包" to "👛", "银行卡" to "💳", "钞票" to "💵", "硬币" to "🪙",
        "礼物" to "🎁", "红包" to "🧧", "气球" to "🎈", "蛋糕" to "🎂", "奖杯" to "🏆",
        "足球" to "⚽", "篮球" to "🏀", "网球" to "🎾", "棒球" to "⚾", "保龄球" to "🎳",
        "游戏" to "🎮", "骰子" to "🎲", "电影" to "🎬", "音乐" to "🎵", "吉他" to "🎸",
        "麦克风" to "🎤", "相机" to "📸", "画笔" to "🖌️", "调色板" to "🎨", "剪刀" to "✂️",
        "狗" to "🐶", "猫" to "🐱", "兔子" to "🐰", "仓鼠" to "🐹", "鸟" to "🐦",
        "鱼" to "🐟", "乌龟" to "🐢", "恐龙" to "🦕", "熊" to "🐻", "熊猫" to "🐼",
        "太阳" to "☀️", "月亮" to "🌙", "星星" to "⭐", "云" to "☁️", "雨" to "🌧️",
        "雪" to "❄️", "火" to "🔥", "水" to "💧", "山" to "⛰️", "海" to "🌊",
        "笑脸" to "😀", "大笑" to "😄", "爱心" to "❤️", "爱心眼" to "😍", "亲吻" to "😘",
        "思考" to "🤔", "酷" to "😎", "哭" to "😭", "生气" to "😠", "睡觉" to "😴",
        "点赞" to "👍", "鼓掌" to "👏", "祈祷" to "🙏", "握手" to "🤝", "招手" to "👋",
        "男人" to "👨", "女人" to "👩", "宝宝" to "👶", "家庭" to "👨‍👩‍👧", "老人" to "👴",
        "医生" to "👨‍⚕️", "学生" to "🧑‍🎓", "厨师" to "👨‍🍳", "警察" to "👮", "工人" to "👷",
        "锁" to "🔒", "钥匙" to "🔑", "锤子" to "🔨", "扳手" to "🔧", "齿轮" to "⚙️",
        "闪光" to "✨", "火焰" to "🔥", "皇冠" to "👑", "宝石" to "💎", "铃铛" to "🔔",
        "音符" to "🎶", "彩虹" to "🌈", "地球" to "🌍", "定位" to "📍", "旗帜" to "🚩",
        "警告" to "⚠️", "问号" to "❓", "对勾" to "✅", "叉" to "❌", "加号" to "➕",
    )

    fun emojiFor(title: String): String = emojiMap[title] ?: "🏷️"

    /** 全部可选颜色（对应原版 colorTypes / 主题色） */
    val palette: List<String> = listOf(
        "#FF8C42", "#F2542D", "#E5383B", "#FFB627", "#F9A03F", "#F7B267",
        "#2A9D8F", "#43AA8B", "#4D908E", "#577590", "#277DA1", "#457B9D",
        "#6D597A", "#8E7DBE", "#B56576", "#C77DFF", "#E56B6F", "#EF476F",
        "#06D6A0", "#118AB2", "#073B4C", "#FFD166", "#F78C6B", "#90BE6D",
        "#A8DADC", "#8D6E63", "#607D8B", "#795548", "#546E7A", "#37474F",
    )
}
