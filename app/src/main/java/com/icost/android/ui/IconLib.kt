package com.icost.android.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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

            add("餐饮", "food_rice", "米饭", Icons.Filled.Restaurant)
            add("餐饮", "food_noodle", "面条", Icons.Filled.RamenDining)
            add("餐饮", "food_burger", "汉堡", Icons.Filled.LunchDining)
            add("餐饮", "food_fries", "薯条", Icons.Filled.Fastfood)
            add("餐饮", "food_coffee", "咖啡", Icons.Filled.LocalCafe)
            add("餐饮", "food_drink", "饮品", Icons.Filled.LocalDrink)
            add("餐饮", "food_beer", "酒水", Icons.Filled.SportsBar)
            add("餐饮", "food_cake", "甜点", Icons.Filled.Cake)
            add("餐饮", "food_ice", "冰淇淋", Icons.Filled.Icecream)
            add("餐饮", "food_pizza", "披萨", Icons.Filled.LocalPizza)
            add("餐饮", "food_breakfast", "早餐", Icons.Filled.BreakfastDining)
            add("餐饮", "food_dinner", "晚餐", Icons.Filled.DinnerDining)
            add("餐饮", "food_soup", "汤品", Icons.Filled.SoupKitchen)
            add("餐饮", "food_meal", "套餐", Icons.Filled.SetMeal)
            add("餐饮", "food_egg", "蛋类", Icons.Filled.Egg)
            add("餐饮", "food_snack", "零食", Icons.Filled.Tapas)

            add("购物", "shop_bag", "购物袋", Icons.Filled.ShoppingBag)
            add("购物", "shop_cart", "购物车", Icons.Filled.ShoppingCart)
            add("购物", "shop_store", "商店", Icons.Filled.Storefront)
            add("购物", "shop_mall", "商场", Icons.Filled.LocalMall)
            add("购物", "shop_grocery", "超市", Icons.Filled.LocalGroceryStore)
            add("购物", "shop_online", "网购", Icons.Filled.LocalConvenienceStore)

            add("日常", "daily_clean", "清洁", Icons.Filled.CleaningServices)
            add("日常", "daily_laundry", "洗衣", Icons.Filled.LocalLaundryService)
            add("日常", "daily_water", "水费", Icons.Filled.WaterDrop)
            add("日常", "daily_power", "电费", Icons.Filled.ElectricalServices)
            add("日常", "daily_gas", "燃气", Icons.Filled.LocalFireDepartment)
            add("日常", "daily_bulb", "日用", Icons.Filled.Lightbulb)
            add("日常", "daily_wifi", "网络", Icons.Filled.Wifi)
            add("日常", "daily_phone", "话费", Icons.Filled.PhoneAndroid)
            add("日常", "daily_soap", "洗护", Icons.Filled.Soap)
            add("日常", "daily_iron", "家务", Icons.Filled.Iron)
            add("日常", "daily_plumb", "维修", Icons.Filled.Plumbing)

            add("居家", "house_home", "住房", Icons.Filled.Home)
            add("居家", "house_bed", "卧室", Icons.Filled.Bed)
            add("居家", "house_chair", "家具", Icons.Filled.Chair)
            add("居家", "house_kitchen", "厨房", Icons.Filled.Kitchen)
            add("居家", "house_bath", "卫浴", Icons.Filled.Bathtub)
            add("居家", "house_tv", "家电", Icons.Filled.Tv)
            add("居家", "house_ac", "空调", Icons.Filled.AcUnit)
            add("居家", "house_garden", "花园", Icons.Filled.Yard)
            add("居家", "house_build", "家装", Icons.Filled.Handyman)
            add("居家", "house_plant", "绿植", Icons.Filled.LocalFlorist)
            add("居家", "house_building", "公寓", Icons.Filled.Apartment)

            add("服饰", "cloth_shirt", "上衣", Icons.Filled.Checkroom)
            add("服饰", "cloth_watch", "手表", Icons.Filled.Watch)
            add("服饰", "cloth_jewel", "首饰", Icons.Filled.Diamond)
            add("服饰", "cloth_bag", "箱包", Icons.Filled.Backpack)
            add("服饰", "cloth_shoe", "鞋靴", Icons.Filled.Dry)
            add("服饰", "cloth_style", "穿搭", Icons.Filled.Style)

            add("美妆", "beauty_face", "护肤", Icons.Filled.Face)
            add("美妆", "beauty_brush", "彩妆", Icons.Filled.Brush)
            add("美妆", "beauty_color", "美甲", Icons.Filled.Colorize)
            add("美妆", "beauty_spa", "美容", Icons.Filled.Spa)
            add("美妆", "beauty_hair", "美发", Icons.Filled.ContentCut)
            add("美妆", "beauty_care", "护理", Icons.Filled.AutoAwesome)

            add("数码", "digital_phone", "手机", Icons.Filled.PhoneIphone)
            add("数码", "digital_pc", "电脑", Icons.Filled.Laptop)
            add("数码", "digital_audio", "耳机", Icons.Filled.Headphones)
            add("数码", "digital_keyboard", "外设", Icons.Filled.Keyboard)
            add("数码", "digital_camera", "相机", Icons.Filled.CameraAlt)
            add("数码", "digital_game", "游戏", Icons.Filled.SportsEsports)
            add("数码", "digital_watch", "智能穿戴", Icons.Filled.Watch)
            add("数码", "digital_memory", "存储", Icons.Filled.SdCard)
            add("数码", "digital_speaker", "音箱", Icons.Filled.Speaker)
            add("数码", "digital_print", "打印", Icons.Filled.Print)

            add("财务", "finance_money", "收入", Icons.Filled.Paid)
            add("财务", "finance_pay", "支出", Icons.Filled.Payments)
            add("财务", "finance_bank", "银行", Icons.Filled.AccountBalance)
            add("财务", "finance_card", "信用卡", Icons.Filled.CreditCard)
            add("财务", "finance_save", "储蓄", Icons.Filled.Savings)
            add("财务", "finance_invest", "投资", Icons.Filled.TrendingUp)
            add("财务", "finance_loan", "贷款", Icons.Filled.RequestQuote)
            add("财务", "finance_bill", "账单", Icons.Filled.Receipt)
            add("财务", "finance_calc", "计算", Icons.Filled.Calculate)
            add("财务", "finance_wallet", "钱包", Icons.Filled.AccountBalanceWallet)

            add("医疗", "health_hospital", "门诊", Icons.Filled.LocalHospital)
            add("医疗", "health_medicine", "药品", Icons.Filled.Medication)
            add("医疗", "health_vaccine", "疫苗", Icons.Filled.Vaccines)
            add("医疗", "health_check", "体检", Icons.Filled.MonitorHeart)
            add("医疗", "health_heal", "治疗", Icons.Filled.Healing)
            add("医疗", "health_service", "医疗", Icons.Filled.MedicalServices)
            add("医疗", "health_blood", "献血", Icons.Filled.Bloodtype)
            add("医疗", "health_sick", "生病", Icons.Filled.Sick)
            add("医疗", "health_mask", "防护", Icons.Filled.Masks)
            add("医疗", "health_emergency", "急诊", Icons.Filled.Emergency)
            add("医疗", "health_insurance", "保险", Icons.Filled.HealthAndSafety)

            add("交通", "traffic_car", "汽车", Icons.Filled.DirectionsCar)
            add("交通", "traffic_bus", "公交", Icons.Filled.DirectionsBus)
            add("交通", "traffic_subway", "地铁", Icons.Filled.DirectionsSubway)
            add("交通", "traffic_train", "火车", Icons.Filled.Train)
            add("交通", "traffic_flight", "飞机", Icons.Filled.Flight)
            add("交通", "traffic_taxi", "打车", Icons.Filled.LocalTaxi)
            add("交通", "traffic_bike", "骑行", Icons.Filled.DirectionsBike)
            add("交通", "traffic_walk", "步行", Icons.Filled.DirectionsWalk)
            add("交通", "traffic_fuel", "加油", Icons.Filled.LocalGasStation)
            add("交通", "traffic_park", "停车", Icons.Filled.LocalParking)
            add("交通", "traffic_charge", "充电", Icons.Filled.EvStation)
            add("交通", "traffic_repair", "车险", Icons.Filled.CarRepair)

            add("运动", "sport_gym", "健身", Icons.Filled.FitnessCenter)
            add("运动", "sport_run", "跑步", Icons.Filled.DirectionsRun)
            add("运动", "sport_ball", "球类", Icons.Filled.SportsBasketball)
            add("运动", "sport_soccer", "足球", Icons.Filled.SportsSoccer)
            add("运动", "sport_tennis", "网球", Icons.Filled.SportsTennis)
            add("运动", "sport_swim", "游泳", Icons.Filled.Pool)
            add("运动", "sport_yoga", "瑜伽", Icons.Filled.SelfImprovement)
            add("运动", "sport_hike", "登山", Icons.Filled.Hiking)
            add("运动", "sport_ski", "滑雪", Icons.Filled.DownhillSkiing)
            add("运动", "sport_surf", "冲浪", Icons.Filled.Surfing)

            add("娱乐", "fun_movie", "电影", Icons.Filled.Movie)
            add("娱乐", "fun_music", "音乐", Icons.Filled.MusicNote)
            add("娱乐", "fun_game", "游戏", Icons.Filled.VideogameAsset)
            add("娱乐", "fun_ktv", "KTV", Icons.Filled.Mic)
            add("娱乐", "fun_party", "聚会", Icons.Filled.Celebration)
            add("娱乐", "fun_ticket", "票务", Icons.Filled.ConfirmationNumber)
            add("娱乐", "fun_show", "演出", Icons.Filled.Theaters)
            add("娱乐", "fun_night", "夜生活", Icons.Filled.Nightlife)

            add("办公", "work_case", "工作", Icons.Filled.Work)
            add("办公", "work_doc", "文档", Icons.Filled.Description)
            add("办公", "work_note", "笔记", Icons.Filled.EditNote)
            add("办公", "work_folder", "资料", Icons.Filled.Folder)
            add("办公", "work_badge", "工牌", Icons.Filled.Badge)
            add("办公", "work_assign", "任务", Icons.Filled.Assignment)
            add("办公", "work_brief", "商务", Icons.Filled.BusinessCenter)

            add("校园", "school_edu", "学费", Icons.Filled.School)
            add("校园", "school_book", "书籍", Icons.Filled.MenuBook)
            add("校园", "school_read", "阅读", Icons.Filled.AutoStories)
            add("校园", "school_lib", "图书馆", Icons.Filled.LocalLibrary)
            add("校园", "school_science", "实验", Icons.Filled.Science)
            add("校园", "school_history", "文化", Icons.Filled.HistoryEdu)
            add("校园", "school_lang", "语言", Icons.Filled.Translate)

            add("旅游", "travel_hotel", "酒店", Icons.Filled.Hotel)
            add("旅游", "travel_bag", "行李", Icons.Filled.Luggage)
            add("旅游", "travel_beach", "海边", Icons.Filled.BeachAccess)
            add("旅游", "travel_map", "地图", Icons.Filled.Map)
            add("旅游", "travel_place", "景点", Icons.Filled.Place)
            add("旅游", "travel_tour", "跟团", Icons.Filled.Tour)
            add("旅游", "travel_explore", "探索", Icons.Filled.TravelExplore)
            add("旅游", "travel_takeoff", "出行", Icons.Filled.FlightTakeoff)

            add("家庭", "family_child", "育儿", Icons.Filled.ChildCare)
            add("家庭", "family_baby", "宝宝", Icons.Filled.ChildFriendly)
            add("家庭", "family_pregnant", "孕产", Icons.Filled.PregnantWoman)
            add("家庭", "family_toy", "玩具", Icons.Filled.SmartToy)
            add("家庭", "family_stroller", "推车", Icons.Filled.Stroller)
            add("家庭", "family_groups", "家庭", Icons.Filled.Groups)
            add("家庭", "family_love", "爱心", Icons.Filled.Favorite)

            add("宠物", "pet_paw", "宠物", Icons.Filled.Pets)
            add("宠物", "pet_food", "宠物粮", Icons.Filled.CrueltyFree)
            add("宠物", "pet_nature", "宠物用品", Icons.Filled.EmojiNature)
            add("宠物", "pet_bug", "驱虫", Icons.Filled.BugReport)
            add("宠物", "pet_forest", "遛宠", Icons.Filled.Forest)

            add("人情", "social_gift", "礼物", Icons.Filled.CardGiftcard)
            add("人情", "social_redpacket", "红包", Icons.Filled.Redeem)
            add("人情", "social_wedding", "婚礼", Icons.Filled.Celebration)
            add("人情", "social_hand", "互助", Icons.Filled.Handshake)
            add("人情", "social_volunteer", "公益", Icons.Filled.VolunteerActivism)

            add("品牌", "brand_shop", "品牌商店", Icons.Filled.Store)
            add("品牌", "brand_coffee", "咖啡品牌", Icons.Filled.LocalCafe)
            add("品牌", "brand_food", "快餐品牌", Icons.Filled.Fastfood)
            add("品牌", "brand_online", "电商品牌", Icons.Filled.ShoppingBasket)

            add("其他", "other_more", "其他", Icons.Filled.Category)
            add("其他", "other_star", "收藏", Icons.Filled.Star)
            add("其他", "other_flag", "标记", Icons.Filled.Flag)
            add("其他", "other_label", "标签", Icons.Filled.LocalOffer)
            add("其他", "other_bookmark", "书签", Icons.Filled.Bookmark)
        }
    }

    val groups: List<String> get() = catalog.map { it.group }.distinct()

    /** 核心映射：iCost 原始 imageName -> 线性图标 */
    fun forKey(key: String): ImageVector {
        explicit[key]?.let { return it }
        val k = key.lowercase()
        // 前缀 + 关键词兜底
        return when {
            k.startsWith("food") || k.startsWith("icon_1") && k in foodIcons -> Icons.Filled.Restaurant
            k.startsWith("shop") -> Icons.Filled.ShoppingBag
            k.startsWith("daily") -> Icons.Filled.Lightbulb
            k.startsWith("digital") -> Icons.Filled.PhoneIphone
            k.startsWith("finance") -> Icons.Filled.AccountBalanceWallet
            k.startsWith("health") -> Icons.Filled.LocalHospital
            k.startsWith("travel") -> Icons.Filled.FlightTakeoff
            k.startsWith("decorator") -> Icons.Filled.Handyman
            k.startsWith("pet") -> Icons.Filled.Pets
            k.startsWith("baby") -> Icons.Filled.ChildCare
            k.startsWith("account") -> Icons.Filled.AccountBalanceWallet
            k.startsWith("income") -> Icons.Filled.Paid
            keyContains(k, "餐", "饭", "食") -> Icons.Filled.Restaurant
            keyContains(k, "购物", "买") -> Icons.Filled.ShoppingBag
            keyContains(k, "交通", "车") -> Icons.Filled.DirectionsCar
            keyContains(k, "住房", "房租") -> Icons.Filled.Home
            keyContains(k, "医疗", "药") -> Icons.Filled.LocalHospital
            keyContains(k, "学习", "书", "教育") -> Icons.Filled.MenuBook
            keyContains(k, "娱乐") -> Icons.Filled.Movie
            keyContains(k, "通讯") -> Icons.Filled.PhoneAndroid
            keyContains(k, "社交", "礼") -> Icons.Filled.CardGiftcard
            keyContains(k, "运动") -> Icons.Filled.FitnessCenter
            keyContains(k, "办公", "工作") -> Icons.Filled.Work
            keyContains(k, "数码", "软件") -> Icons.Filled.PhoneIphone
            keyContains(k, "服饰", "美妆", "护肤") -> Icons.Filled.Checkroom
            keyContains(k, "银行") -> Icons.Filled.AccountBalance
            else -> Icons.Filled.Category
        }
    }

    private fun keyContains(k: String, vararg parts: String): Boolean = parts.any { k.contains(it) }

    private val foodIcons = setOf("icon_26", "icon_28", "icon_29", "icon_146", "icon_45", "icon_46")

    /** iCost 里出现频率最高的 imageName 精确映射 */
    private val explicit: Map<String, ImageVector> by lazy {
        mapOf(
            // 预设模板（presetCategory.plist）里出现的键
            "餐饮" to Icons.Filled.Restaurant,
            "购物" to Icons.Filled.ShoppingBag,
            "服饰" to Icons.Filled.Checkroom,
            "日用" to Icons.Filled.Lightbulb,
            "数码" to Icons.Filled.PhoneIphone,
            "美妆" to Icons.Filled.Face,
            "护肤" to Icons.Filled.Spa,
            "住房" to Icons.Filled.Home,
            "交通" to Icons.Filled.DirectionsCar,
            "娱乐" to Icons.Filled.Movie,
            "医疗" to Icons.Filled.LocalHospital,
            "通讯" to Icons.Filled.PhoneAndroid,
            "汽车" to Icons.Filled.DirectionsCar,
            "学习" to Icons.Filled.MenuBook,
            "办公" to Icons.Filled.Work,
            "运动" to Icons.Filled.FitnessCenter,
            "社交" to Icons.Filled.CardGiftcard,
            "维修" to Icons.Filled.Handyman,
            "书籍" to Icons.Filled.MenuBook,
            "教育" to Icons.Filled.School,
            "家人" to Icons.Filled.Groups,
            "礼金" to Icons.Filled.Redeem,
            "礼物" to Icons.Filled.CardGiftcard,
            "银行" to Icons.Filled.AccountBalance,
            "房租" to Icons.Filled.Home,
            "水电费" to Icons.Filled.WaterDrop,
            "设备" to Icons.Filled.Devices,
            "进货采购" to Icons.Filled.LocalShipping,
            "员工薪资" to Icons.Filled.Groups,
            "交税" to Icons.Filled.RequestQuote,
            "团费" to Icons.Filled.Tour,
            "酒店" to Icons.Filled.Hotel,
            "交通出行" to Icons.Filled.DirectionsCar,
            "景点门票" to Icons.Filled.ConfirmationNumber,
            "疫苗" to Icons.Filled.Vaccines,
            "孕产检" to Icons.Filled.PregnantWoman,
            "奶粉" to Icons.Filled.ChildFriendly,
            "辅食" to Icons.Filled.SetMeal,
            "童装" to Icons.Filled.Checkroom,
            "玩具" to Icons.Filled.SmartToy,
            "加油费" to Icons.Filled.LocalGasStation,
            "停车费" to Icons.Filled.LocalParking,
            "洗车费" to Icons.Filled.CarRepair,
            "充电" to Icons.Filled.EvStation,
            "车险" to Icons.Filled.HealthAndSafety,
            "车检" to Icons.Filled.FactCheck,
            "家装建材" to Icons.Filled.Handyman,
            "家具" to Icons.Filled.Chair,
            "家电" to Icons.Filled.Tv,
            "卫浴" to Icons.Filled.Bathtub,
            "装饰" to Icons.Filled.LocalFlorist,
            "人工费用" to Icons.Filled.Construction,
            "主粮" to Icons.Filled.SetMeal,
            "零食" to Icons.Filled.Tapas,
            "宠物用品" to Icons.Filled.EmojiNature,
            "宠物健康" to Icons.Filled.Healing,
            "宠物玩具" to Icons.Filled.SmartToy,
            "宠物美容" to Icons.Filled.Spa,
            "结婚照" to Icons.Filled.PhotoCamera,
            "婚戒" to Icons.Filled.Diamond,
            "婚礼" to Icons.Filled.Celebration,
            "婚宴" to Icons.Filled.Restaurant,
            "蜜月旅行" to Icons.Filled.FlightTakeoff,
            "红包" to Icons.Filled.Redeem,
            "请客" to Icons.Filled.Restaurant,
            "代付" to Icons.Filled.Payments,
            "孝敬长辈" to Icons.Filled.VolunteerActivism,
            "日常" to Icons.Filled.Lightbulb,
            "三餐" to Icons.Filled.Restaurant,
            "零食" to Icons.Filled.Tapas,
            "水果" to Icons.Filled.LocalFlorist,
            "蔬菜" to Icons.Filled.Grass,
            "房租" to Icons.Filled.Home,
            "公交" to Icons.Filled.DirectionsBus,
            "地铁" to Icons.Filled.DirectionsSubway,
            "火车" to Icons.Filled.Train,
            "飞机" to Icons.Filled.Flight,
            "打车" to Icons.Filled.LocalTaxi,
            "门诊" to Icons.Filled.LocalHospital,
            "住院" to Icons.Filled.Hotel,
            "体检" to Icons.Filled.MonitorHeart,
            "保险" to Icons.Filled.HealthAndSafety,
            "应用软件" to Icons.Filled.Apps,
            // 账户
            "account_cash" to Icons.Filled.Payments,
            "account_saving" to Icons.Filled.AccountBalance,
            "account_credit" to Icons.Filled.CreditCard,
            "account_invest" to Icons.Filled.TrendingUp,
            "account_debt" to Icons.Filled.RequestQuote,
            "account_external" to Icons.Filled.AccountBalanceWallet,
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
