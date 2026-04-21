package com.shinki.store.data

object DatabaseSeeder {

    suspend fun seedIfEmpty(db: AppDatabase) {
        val dao = db.productDao()
        if (dao.getAllOrderedByName().isNotEmpty()) return
        val products = listOf(
            Product(
                id = 1,
                name = "Масло моторное ЛУКОЙЛ Стандарт 10w40 5 л",
                priceRub = 1199,
                description = "Полусинтетическое моторное масло всесезонного применения для бензиновых и дизельных двигателей.",
                imageStyle = 1,
                isPopular = true
            ),
            Product(
                id = 2,
                name = "Автошина Nokian Hakkapeliitta R3 205/55 R16",
                priceRub = 20199,
                description = "Зимняя нешипованная шина для легковых автомобилей.",
                imageStyle = 2,
                isPopular = true
            ),
            Product(
                id = 3,
                name = "Клапана выпускные комплект Веста 1.8",
                priceRub = 1599,
                description = "Выпускные клапаны для ремонта ГБЦ.",
                imageStyle = 3,
                isPopular = true
            ),
            Product(
                id = 4,
                name = "City Up Салфетка автомобильная, 1 шт.",
                priceRub = 299,
                description = "Салфетка для ухода за кузовом и салоном.",
                imageStyle = 1,
                isPopular = false
            ),
            Product(
                id = 5,
                name = "Скребок для уборки снега с крыши",
                priceRub = 469,
                description = "Скребок для очистки стёкол от льда и снега.",
                imageStyle = 2,
                isPopular = false
            ),
            Product(
                id = 6,
                name = "Ароматизатор Mercedes-Benz Nightlife Mood",
                priceRub = 677,
                description = "Ароматизатор для салона автомобиля.",
                imageStyle = 3,
                isPopular = false
            ),
            Product(
                id = 7,
                name = "Двигатель 1NEW новый Тойота Королла 1zz-fe 1.8l",
                priceRub = 81599,
                description = "Контрактный / новый двигатель в сборе (пример).",
                imageStyle = 1,
                isPopular = false
            ),
            Product(
                id = 8,
                name = "Шестерня на электродвигатель 16T для Sprint 2",
                priceRub = 1798,
                description = "Комплект шестерён для механической коробки.",
                imageStyle = 2,
                isPopular = false
            ),
            Product(
                id = 9,
                name = "Головка цилиндра с клапанами (для дв. КАМАЗ-740)",
                priceRub = 24399,
                description = "ГБЦ после капремонта / новая (пример).",
                imageStyle = 3,
                isPopular = false
            )
        )
        dao.insertAll(products)
    }
}
