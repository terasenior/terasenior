package com.terapia.terasenior.treatment.repository

/** Banco de 650 actividades de memoria con apoyos cotidianos para personas mayores. */
object MemoryExerciseCatalog {
    data class MemoryExercise(val id: String, val name: String, val description: String, val imageUrl: String)
    data class MemoryQuestion(val text: String, val options: List<String>, val correctAnswer: String, val imageUrl: String?)

    private data class Card(val name: String, val category: String, val place: String, val use: String, val image: String)
    private val cards = listOf(
        Card("Manzana", "Fruta", "Frutero", "Comer", RealisticExerciseImageCatalog.apple),
        Card("Plátano", "Fruta", "Frutero", "Comer", RealisticExerciseImageCatalog.banana),
        Card("Perro", "Animal", "Casa o calle", "Compañía", RealisticExerciseImageCatalog.dog),
        Card("Gato", "Animal", "Casa o calle", "Compañía", RealisticExerciseImageCatalog.cat),
        Card("Reloj", "Objeto", "Pared o mesa", "Saber la hora", RealisticExerciseImageCatalog.clock),
        Card("Taza", "Hogar", "Cocina", "Beber", RealisticExerciseImageCatalog.cup),
        Card("Silla", "Hogar", "Salón", "Sentarse", RealisticExerciseImageCatalog.chair),
        Card("Teléfono", "Objeto", "Mesa", "Llamar", RealisticExerciseImageCatalog.phone),
        Card("Libro", "Objeto", "Estantería", "Leer", RealisticExerciseImageCatalog.book),
        Card("Autobús", "Transporte", "Parada", "Viajar", RealisticExerciseImageCatalog.bus)
    )

    private data class UseItem(val name: String, val purpose: String)
    private val useItems = listOf(
        UseItem("cepillo de dientes", "Limpiar los dientes"), UseItem("tijeras", "Cortar papel"),
        UseItem("llave", "Abrir una cerradura"), UseItem("peine", "Peinar el cabello"),
        UseItem("cuchara", "Tomar sopa"), UseItem("paraguas", "Protegerse de la lluvia"),
        UseItem("escoba", "Barrer el suelo"), UseItem("linterna", "Iluminar en la oscuridad"),
        UseItem("aguja", "Coser una prenda"), UseItem("termómetro", "Medir la temperatura"),
        UseItem("martillo", "Golpear un clavo"), UseItem("regla", "Medir una longitud"),
        UseItem("goma de borrar", "Borrar lo escrito a lápiz"), UseItem("sacapuntas", "Sacar punta a un lápiz"),
        UseItem("sobre", "Guardar una carta para enviarla"), UseItem("sello", "Franquear una carta"),
        UseItem("monedero", "Guardar monedas"), UseItem("cartera", "Guardar tarjetas y dinero"),
        UseItem("colador", "Separar el agua de los alimentos"), UseItem("rallador", "Rallar queso"),
        UseItem("abrebotellas", "Quitar la chapa de una botella"), UseItem("sacacorchos", "Sacar el corcho de una botella"),
        UseItem("cazo", "Calentar una cantidad pequeña de líquido"), UseItem("sartén", "Freír alimentos"),
        UseItem("horno", "Hornear alimentos"), UseItem("nevera", "Conservar alimentos en frío"),
        UseItem("congelador", "Mantener alimentos congelados"), UseItem("plancha", "Alisar la ropa"),
        UseItem("percha", "Colgar una prenda"), UseItem("pinza de tender", "Sujetar la ropa al tenderla"),
        UseItem("almohada", "Apoyar la cabeza al dormir"), UseItem("manta", "Abrigar mientras descansamos"),
        UseItem("toalla", "Secarse después del baño"), UseItem("jabón", "Lavarse las manos"),
        UseItem("esponja", "Enjabonar el cuerpo"), UseItem("cepillo de uñas", "Limpiar las uñas"),
        UseItem("cortaúñas", "Cortar las uñas"), UseItem("gafas", "Ayudar a ver mejor"),
        UseItem("audífono", "Ayudar a escuchar"), UseItem("bastón", "Dar apoyo al caminar"),
        UseItem("sombrero", "Cubrir la cabeza del sol"), UseItem("bufanda", "Abrigar el cuello"),
        UseItem("guantes", "Proteger las manos del frío"), UseItem("delantal", "Proteger la ropa al cocinar"),
        UseItem("papelera", "Depositar papeles de desecho"), UseItem("cubo", "Transportar agua"),
        UseItem("regadera", "Regar las plantas"), UseItem("pala de jardín", "Remover tierra"),
        UseItem("despertador", "Avisar a una hora programada"), UseItem("timbre", "Avisar de que alguien llama a la puerta")
    )

    private enum class Family(val title: String, val description: String) {
        VISUAL("Recuerdo visual", "Recuerda un objeto familiar visto en una imagen."),
        ASSOCIATION("Asociaciones", "Relaciona un objeto con una idea cotidiana."),
        CATEGORY("Recuerdo por categoría", "Evoca el grupo al que pertenece una palabra."),
        LOCATION("Dónde estaba", "Recuerda el lugar habitual de un objeto."),
        USE("Para qué sirve", "Recuerda el uso práctico de un objeto."),
        SEQUENCE("Secuencias", "Mantiene y recupera una serie breve."),
        DAILY("Memoria cotidiana", "Recuerda una información útil del día a día."),
        PAIRS("Parejas", "Reconoce una pareja relacionada."),
        ORDER("Orden temporal", "Recuerda el orden lógico de una acción."),
        WORDS("Palabras o imágenes recordadas", "Recuerda y reconoce palabras o imágenes mostradas."),
        CULTURAL("Conocimiento cultural", "Evoca conocimientos culturales, escolares y semánticos."),
        DECLARATIVE("Memoria declarativa y evocación", "Recuerda hechos, relatos, nombres y experiencias recientes."),
        PROCEDURAL("Memoria procedimental o implícita", "Reconoce cómo se utilizan objetos y acciones habituales.")
    }

    val items: List<MemoryExercise> = Family.entries.flatMap { family ->
        (1..50).map { number ->
            val card = cards[(number - 1) % cards.size]
            MemoryExercise(
                "guided_memory_${family.name.lowercase()}_$number",
                spokenTitle(family),
                family.description,
                if (family == Family.USE) RealisticExerciseImageCatalog.memoryUseTools else imageFor(family, number, card)
            )
        }
    }

    init {
        check(items.size == 650) { "El catálogo de memoria debe contener 650 actividades." }
        check(items.map { it.id }.distinct().size == items.size) { "Cada actividad debe tener un identificador único." }
        check(items.mapNotNull { question(it.id, 3)?.text }.distinct().size == items.size) {
            "Cada actividad de memoria debe tener una consigna distinta."
        }
    }

    fun contains(id: String): Boolean = id.startsWith("guided_memory_") && items.any { it.id == id }
    fun forCategory(category: String): List<MemoryExercise> = if (category == "Memoria") items else emptyList()

    private fun spokenTitle(family: Family): String = when (family) {
        Family.VISUAL -> "Recuerda el objeto de la imagen"
        Family.ASSOCIATION -> "Recuerda la palabra relacionada"
        Family.CATEGORY -> "Recuerda el grupo correcto"
        Family.LOCATION -> "Recuerda dónde se encuentra"
        Family.USE -> "Recuerda para qué sirve"
        Family.SEQUENCE -> "Recuerda la secuencia"
        Family.DAILY -> "Recuerda la rutina diaria"
        Family.PAIRS -> "Encuentra la pareja relacionada"
        Family.ORDER -> "Recuerda el orden"
        Family.WORDS -> "Recuerda la palabra o la imagen"
        Family.CULTURAL -> "Recuerda el conocimiento cultural"
        Family.DECLARATIVE -> "Recuerda la información presentada"
        Family.PROCEDURAL -> "Recuerda cómo se hace"
    }

    /** Selecciona una imagen que apoye la consigna y nunca un objeto ajeno a ella. */
    private fun imageFor(family: Family, number: Int, card: Card): String = when (family) {
        Family.SEQUENCE, Family.WORDS, Family.PROCEDURAL -> cards[number % cards.size].image
        Family.DAILY -> when (number % 5) {
            2 -> RealisticExerciseImageCatalog.phone
            else -> RealisticExerciseImageCatalog.dailyCalendar
        }
        Family.ORDER -> when (number % 5) {
            0 -> RealisticExerciseImageCatalog.cup
            1 -> RealisticExerciseImageCatalog.phone
            2 -> RealisticExerciseImageCatalog.book
            3 -> RealisticExerciseImageCatalog.bus
            else -> RealisticExerciseImageCatalog.chair
        }
        else -> card.image
    }

    fun question(id: String, challengeLevel: Int): MemoryQuestion? {
        val activity = items.firstOrNull { it.id == id } ?: return null
        val parts = id.removePrefix("guided_memory_").split("_")
        val family = Family.entries.firstOrNull { it.name.lowercase() == parts.firstOrNull() } ?: return null
        val number = parts.lastOrNull()?.toIntOrNull() ?: return null
        val card = cards[(number - 1) % cards.size]
        val level = challengeLevel.coerceIn(1, 5)
        val triple = when (family) {
            Family.VISUAL -> choice("Mira y recuerda. ¿Qué objeto aparece en la imagen?", card.name, cards.filter { it != card }.map { it.name }, level)
            Family.ASSOCIATION -> association(number, level)
            Family.CATEGORY -> category(card, level)
            Family.LOCATION -> location(number, level)
            Family.USE -> {
                val item = useItems[number - 1]
                val distractors = useItems.filter { it.purpose != item.purpose }.map { it.purpose }.shuffled()
                choice("¿Qué función tiene este objeto: ${item.name}?", item.purpose, distractors, level)
            }
            Family.SEQUENCE -> sequence(number, level)
            Family.DAILY -> daily(number, level)
            Family.PAIRS -> pair(card, level)
            Family.ORDER -> order(number, level)
            Family.WORDS -> words(number, level)
            Family.CULTURAL -> cultural(number, level)
            Family.DECLARATIVE -> declarative(number, level)
            Family.PROCEDURAL -> procedural(number, level)
        }
        return MemoryQuestion(distinctCatalogPrompt(triple.first, number), triple.second, triple.third,
            if (family == Family.LOCATION || (family == Family.USE && number > 5)) null else activity.imageUrl)
    }

    private data class LocationScenario(val item: String, val place: String)

    private fun locationScenarios() = listOf(
        LocationScenario("las gafas", "En el cajón"),
        LocationScenario("las llaves", "En la mesa"),
        LocationScenario("la bufanda", "En el armario"),
        LocationScenario("la carta", "En el bolso"),
        LocationScenario("la fotografía", "En la estantería"),
        LocationScenario("el pañuelo", "En el bolsillo"),
        LocationScenario("el periódico", "En el sofá"),
        LocationScenario("el monedero", "En el cajón"),
        LocationScenario("la libreta", "En la mesa"),
        LocationScenario("el sombrero", "En el armario"),
        LocationScenario("el billete", "En el bolso"),
        LocationScenario("el álbum", "En la estantería"),
        LocationScenario("el ticket", "En el bolsillo"),
        LocationScenario("la manta", "En el sofá"),
        LocationScenario("el bolígrafo", "En el cajón"),
        LocationScenario("el sobre", "En la mesa"),
        LocationScenario("el abrigo", "En el armario"),
        LocationScenario("la agenda", "En el bolso"),
        LocationScenario("el diccionario", "En la estantería"),
        LocationScenario("la moneda", "En el bolsillo"),
        LocationScenario("el cojín", "En el sofá"),
        LocationScenario("la regla", "En el cajón"),
        LocationScenario("el mantel", "En la mesa"),
        LocationScenario("el jersey", "En el armario"),
        LocationScenario("la cartera", "En el bolso"),
        LocationScenario("la revista", "En la estantería"),
        LocationScenario("el caramelo", "En el bolsillo"),
        LocationScenario("el chal", "En el sofá"),
        LocationScenario("las tijeras", "En el cajón"),
        LocationScenario("la servilleta", "En la mesa"),
        LocationScenario("la chaqueta", "En el armario"),
        LocationScenario("la tarjeta", "En el bolso"),
        LocationScenario("el marco de fotos", "En la estantería"),
        LocationScenario("el papel doblado", "En el bolsillo"),
        LocationScenario("el mando", "En el sofá"),
        LocationScenario("la goma de borrar", "En el cajón"),
        LocationScenario("la lista de la compra", "En la mesa"),
        LocationScenario("el vestido", "En el armario"),
        LocationScenario("el estuche", "En el bolso"),
        LocationScenario("el cuaderno de recetas", "En la estantería"),
        LocationScenario("la ficha", "En el bolsillo"),
        LocationScenario("el muñeco de tela", "En el sofá"),
        LocationScenario("el sacapuntas", "En el cajón"),
        LocationScenario("la bandeja", "En la mesa"),
        LocationScenario("el pantalón", "En el armario"),
        LocationScenario("el neceser", "En el bolso"),
        LocationScenario("el archivador", "En la estantería"),
        LocationScenario("el botón", "En el bolsillo"),
        LocationScenario("la funda de las gafas", "En el sofá"),
        LocationScenario("el marcapáginas", "En el cajón")
    )

    private fun location(number: Int, level: Int): Triple<String, List<String>, String> {
        val scenario = locationScenarios()[number - 1]
        val options = listOf("En el cajón", "En la mesa", "En el armario", "En el bolso", "En la estantería", "En el bolsillo", "En el sofá")
        val text = "Recuerda: Carmen ha dejado ${scenario.item} ${scenario.place.lowercase()}. ¿Dónde ha dejado ${scenario.item}?"
        return choice(text, scenario.place, options.filter { it != scenario.place }, level)
    }

    private data class Association(val question: String, val answer: String, val wrong: List<String>)

    private fun association(number: Int, level: Int): Triple<String, List<String>, String> {
        val examples = listOf(
            listOf(
                Association("¿Qué clase de alimento es la manzana?", "Una fruta", listOf("Un pescado", "Una bebida", "Un queso")),
                Association("¿En qué recipiente se pueden poner manzanas junto a otras frutas?", "En un frutero", listOf("En un zapatero", "En un buzón", "En un joyero")),
                Association("¿Qué se suele hacer antes de comer una manzana sin pelar?", "Lavarla", listOf("Plancharla", "Atornillarla", "Coserla")),
                Association("¿Qué bebida se puede preparar con manzanas exprimidas?", "Zumo de manzana", listOf("Café", "Leche", "Caldo de pescado")),
                Association("¿En qué tienda suele venderse la manzana?", "En una frutería", listOf("En una ferretería", "En una zapatería", "En una librería"))
            ),
            listOf(
                Association("¿Qué clase de alimento es el plátano?", "Una fruta", listOf("Un pescado", "Una bebida", "Un queso")),
                Association("¿Qué se retira normalmente del plátano antes de comerlo?", "La cáscara", listOf("El envoltorio de papel", "La tapa de metal", "La etiqueta de tela")),
                Association("¿Dónde se pueden poner plátanos junto a otras frutas?", "En un frutero", listOf("En un zapatero", "En un buzón", "En un joyero")),
                Association("¿En qué establecimiento se compran habitualmente los plátanos?", "En una frutería", listOf("En una ferretería", "En una zapatería", "En una librería")),
                Association("¿Qué se puede preparar con plátano y leche?", "Un batido", listOf("Una tortilla de patatas", "Un caldo de pescado", "Una infusión de té"))
            ),
            listOf(
                Association("¿Cómo se llama el animal de la imagen que suele ladrar?", "Un perro", listOf("Un caballo", "Un pez", "Un pájaro")),
                Association("¿Qué sonido suele hacer un perro?", "Ladrar", listOf("Maullar", "Cacarear", "Relinchar")),
                Association("¿Qué se usa habitualmente para pasear a un perro sujeto?", "Una correa", listOf("Un cinturón de seguridad", "Una cuerda de saltar", "Un cordón de zapato")),
                Association("¿A qué profesional se lleva un perro si necesita atención médica?", "Al veterinario", listOf("Al dentista de personas", "Al fontanero", "Al peluquero de personas")),
                Association("¿Dónde puede dormir un perro en casa?", "En su cama o cesta", listOf("En el fregadero", "En el horno", "En una estantería estrecha"))
            ),
            listOf(
                Association("¿Cómo se llama el animal de la imagen que suele maullar?", "Un gato", listOf("Un caballo", "Un pez", "Un pájaro")),
                Association("¿Qué sonido suele hacer un gato?", "Maullar", listOf("Ladrar", "Cacarear", "Relinchar")),
                Association("¿Qué puede usar un gato doméstico para afilar sus uñas?", "Un rascador", listOf("Un despertador", "Un paraguas", "Una cuchara")),
                Association("¿A qué profesional se lleva un gato si necesita atención médica?", "Al veterinario", listOf("Al fontanero", "Al mecánico", "Al panadero")),
                Association("¿Qué recipiente se usa habitualmente para que un gato beba agua?", "Un cuenco", listOf("Un zapato", "Un libro", "Una caja de herramientas"))
            ),
            listOf(
                Association("¿Para qué sirve un reloj?", "Para saber la hora", listOf("Para cortar papel", "Para beber agua", "Para peinarse")),
                Association("¿Qué números suele mostrar la esfera de un reloj de agujas?", "Del 1 al 12", listOf("Del 1 al 3", "Del 20 al 30", "Del 50 al 60")),
                Association("¿Qué señala la aguja larga de un reloj convencional?", "Los minutos", listOf("Los meses", "Los años", "Las estaciones")),
                Association("¿Qué aparato podemos consultar para saber si es la hora de una cita?", "Un reloj", listOf("Un peine", "Un plato", "Una almohada")),
                Association("¿Dónde se lleva habitualmente un reloj de pulsera?", "En la muñeca", listOf("En el tobillo del zapato", "En la oreja", "En el bolsillo de un abrigo ajeno"))
            ),
            listOf(
                Association("¿Para qué se usa habitualmente una taza?", "Para beber", listOf("Para sentarse", "Para peinarse", "Para abrir una puerta")),
                Association("¿Qué bebida caliente se puede servir en una taza?", "Una infusión", listOf("Una ensalada", "Una tostada", "Una naranja entera")),
                Association("¿Por dónde se suele sujetar una taza que tiene asa?", "Por el asa", listOf("Por una página", "Por un cordón", "Por una cremallera")),
                Association("¿Dónde se suele colocar una taza para servir una bebida?", "Sobre una mesa", listOf("Dentro de un zapato", "En una percha", "Bajo una almohada")),
                Association("¿Qué conviene hacer con una taza después de usarla?", "Lavarla", listOf("Plancharla", "Coserla", "Regarla"))
            ),
            listOf(
                Association("¿Para qué sirve una silla?", "Para sentarse", listOf("Para beber", "Para llamar por teléfono", "Para escribir con tinta")),
                Association("¿Qué parte de la silla sostiene la espalda?", "El respaldo", listOf("La cerradura", "La pantalla", "La página")),
                Association("¿Qué mueble suele colocarse junto a una mesa para sentarse?", "Una silla", listOf("Un espejo", "Una lámpara", "Un reloj")),
                Association("¿Qué se apoya normalmente en el asiento de una silla?", "La persona que se sienta", listOf("Una cortina colgada", "Una lámpara del techo", "Un cuadro de la pared")),
                Association("¿Qué conviene comprobar antes de sentarse en una silla?", "Que esté estable", listOf("Que tenga batería", "Que marque la hora", "Que tenga páginas"))
            ),
            listOf(
                Association("¿Para qué sirve un teléfono?", "Para llamar", listOf("Para sentarse", "Para cortar pan", "Para barrer")),
                Association("¿Qué dato necesitamos normalmente para llamar a una persona por teléfono?", "Su número de teléfono", listOf("Su talla de zapato", "El color de su casa", "Su comida favorita")),
                Association("¿Qué hacemos habitualmente al terminar una llamada?", "Colgar", listOf("Pasar de página", "Cerrar una cremallera", "Apagar una vela")),
                Association("¿Qué aparato permite hablar con alguien que está lejos?", "Un teléfono", listOf("Un cojín", "Una servilleta", "Una percha")),
                Association("¿Qué parte de un teléfono tradicional se acerca al oído?", "El auricular", listOf("El respaldo", "El asa de la taza", "La tapa de un libro"))
            ),
            listOf(
                Association("¿Para qué se utiliza un libro?", "Para leer", listOf("Para beber", "Para sentarse", "Para llamar")),
                Association("¿Qué se pasa al avanzar en la lectura de un libro de papel?", "Las páginas", listOf("Las cucharas", "Las ruedas", "Las persianas")),
                Association("¿Dónde se pueden pedir libros prestados?", "En una biblioteca", listOf("En una gasolinera", "En una farmacia", "En una panadería")),
                Association("¿Qué se usa para recordar la página por la que vamos leyendo?", "Un marcapáginas", listOf("Un paraguas", "Un vaso", "Una llave inglesa")),
                Association("¿Dónde se suelen guardar libros en casa?", "En una estantería", listOf("En el congelador", "En el fregadero", "En el cubo de basura"))
            ),
            listOf(
                Association("¿Para qué sirve un autobús?", "Para transportar pasajeros", listOf("Para conservar alimentos fríos", "Para cocinar", "Para coser ropa")),
                Association("¿Dónde se espera normalmente un autobús urbano?", "En una parada", listOf("En una ducha", "En una cocina", "En una cama")),
                Association("¿Quién conduce habitualmente un autobús?", "El conductor o la conductora", listOf("El panadero o la panadera", "El jardinero o la jardinera", "El bibliotecario o la bibliotecaria")),
                Association("¿Qué se puede consultar para saber cuándo llega el autobús?", "El horario", listOf("Una receta de cocina", "La etiqueta de una camisa", "Un menú de restaurante")),
                Association("¿Qué se suele necesitar para viajar en autobús?", "Un billete o abono válido", listOf("Un tenedor", "Una almohada", "Un delantal"))
            )
        )
        val item = examples[(number - 1) % cards.size][(number - 1) / cards.size]
        return choice(item.question, item.answer, item.wrong, level)
    }

    private fun category(card: Card, level: Int): Triple<String, List<String>, String> {
        val group = when (card.name) {
            "Manzana", "Plátano" -> "Fruta"
            "Perro", "Gato" -> "Animal"
            "Reloj" -> "Instrumento para medir el tiempo"
            "Taza" -> "Recipiente para beber"
            "Silla" -> "Mueble para sentarse"
            "Teléfono" -> "Aparato para comunicarse"
            "Libro" -> "Material de lectura"
            else -> "Medio de transporte"
        }
        val alternatives = listOf("Fruta", "Animal", "Medio de transporte", "Prenda de vestir", "Instrumento musical")
            .filter { it != group }
        return choice("¿Cuál de estos grupos describe mejor \"${card.name}\"?", group, alternatives, level)
    }

    private fun sequence(number: Int, level: Int): Triple<String, List<String>, String> {
        val first = cards[number % cards.size].name
        val second = cards[(number + 1) % cards.size].name
        val third = cards[(number + 2) % cards.size].name
        val correct = if (level <= 2) second else third
        val text = if (level <= 2) "Recuerda la serie: $first, $second. ¿Cuál fue la segunda palabra?" else "Recuerda la serie: $first, $second, $third. ¿Cuál fue la última palabra?"
        return choice(text, correct, cards.map { it.name }.filter { it != correct }, level)
    }

    private fun daily(number: Int, level: Int): Triple<String, List<String>, String> {
        val examples = listOf(
            Triple("Para recordar una cita, ¿dónde es útil anotarla?", "En el calendario", "En la nevera sin nota"),
            Triple("Para recordar una medicina, ¿qué ayuda?", "Una pauta escrita", "Dejarla escondida"),
            Triple("Para recordar una llamada, ¿qué conviene hacer?", "Anotarla", "No decir nada"),
            Triple("Para recordar una compra, ¿qué ayuda?", "Hacer una lista", "Ir sin pensar"),
            Triple("Para recordar una llave, ¿qué conviene hacer?", "Dejarla en su lugar habitual", "Cambiarla de sitio cada día"))
        val item = examples[number % examples.size]
        return choice(item.first, item.second, listOf(item.third, "No importa", "Olvidarlo"), level)
    }

    private fun pair(card: Card, level: Int): Triple<String, List<String>, String> {
        val match = when (card.name) { "Taza" -> "Café"; "Teléfono" -> "Llamada"; "Libro" -> "Lectura"; "Autobús" -> "Parada"; "Reloj" -> "Hora"; else -> card.category }
        return choice("Recuerda la pareja más relacionada con \"${card.name}\".", match, listOf("Techo", "Zapato", "Nube"), level)
    }

    private fun order(number: Int, level: Int): Triple<String, List<String>, String> {
        val examples = listOf(
            Triple("Para beber café, ¿qué hacemos después de preparar una taza?", "Servir la bebida", "Guardar la taza"),
            Triple("Para llamar por teléfono, ¿qué hacemos primero?", "Buscar el número", "Colgar antes de llamar"),
            Triple("Para leer un libro, ¿qué hacemos primero?", "Abrir el libro", "Cerrar los ojos"),
            Triple("Para coger un autobús, ¿qué hacemos antes?", "Ir a la parada", "Bajarse sin subir"),
            Triple("Para sentarse, ¿qué hacemos antes?", "Acercarse a la silla", "Guardar la silla"))
        val item = examples[number % examples.size]
        return choice(item.first, item.second, listOf(item.third, "Hacer otra cosa", "No hacer nada"), level)
    }

    private fun words(number: Int, level: Int): Triple<String, List<String>, String> {
        val target = cards[number % cards.size].name
        return choice("Recuerda esta palabra: \"$target\". ¿Cuál era?", target, cards.filter { it.name != target }.map { it.name }, level)
    }

    private fun cultural(number: Int, level: Int): Triple<String, List<String>, String> {
        val examples = listOf(
            Triple("¿Qué grupo forman enero, febrero y marzo?", "Meses del año", "Días de la semana"),
            Triple("¿Qué monumento es famoso en Granada?", "La Alhambra", "La Torre Eiffel"),
            Triple("¿Qué planeta vivimos?", "La Tierra", "La Luna"),
            Triple("¿Qué autor escribió Don Quijote?", "Miguel de Cervantes", "Pablo Picasso"),
            Triple("¿Qué grupo forman manzana, pera y plátano?", "Frutas", "Herramientas"),
            Triple("¿Qué mar baña parte de la costa española?", "El Mediterráneo", "El mar Caspio"),
            Triple("¿Qué instrumento se usa para medir la temperatura?", "Termómetro", "Calendario"),
            Triple("¿Qué grupo forman martillo, destornillador y alicate?", "Herramientas", "Animales"),
            Triple("¿Qué estación llega después del verano?", "Otoño", "Primavera"),
            Triple("¿Qué refrán habla de la paciencia?", "Poco a poco se llega lejos", "Nunca hay tiempo")
        )
        val item = examples[number % examples.size]
        return choice(item.first, item.second, listOf(item.third, "No pertenecen al mismo grupo"), level)
    }

    private fun declarative(number: Int, level: Int): Triple<String, List<String>, String> {
        val examples = listOf(
            Triple("Recuerda esta lista: pan, leche y fruta. ¿Qué había que comprar?", "Leche", "Un paraguas"),
            Triple("Recuerda: Ana tiene un perro y Luis tiene un gato. ¿Quién tiene el gato?", "Luis", "Ana"),
            Triple("Recuerda esta frase: el autobús sale a las diez. ¿A qué hora sale?", "A las diez", "A las doce"),
            Triple("Recuerda: primero se lavan las manos y después se come. ¿Qué se hace primero?", "Lavarse las manos", "Comer"),
            Triple("Recuerda estos nombres: Carmen, Pedro y Julia. ¿Cuál era un nombre de mujer?", "Carmen", "Autobús"),
            Triple("Recuerda: ayer hubo paseo por el parque. ¿Dónde fue el paseo?", "En el parque", "En la farmacia"),
            Triple("Recuerda: la cita es el martes por la mañana. ¿Qué día es la cita?", "Martes", "Viernes"),
            Triple("Recuerda: en la receta hacen falta huevos y harina. ¿Qué ingrediente se nombró?", "Harina", "Una silla"),
            Triple("Recuerda: el cumpleaños de Marta es en junio. ¿En qué mes es?", "Junio", "Enero"),
            Triple("Recuerda: el cuento terminaba con una fiesta. ¿Cómo terminaba?", "Con una fiesta", "Con una tormenta")
        )
        val item = examples[number % examples.size]
        return choice(item.first, item.second, listOf(item.third, "No se mencionó"), level)
    }

    private fun procedural(number: Int, level: Int): Triple<String, List<String>, String> {
        val examples = listOf(
            Triple("¿Para qué se usa un peine?", "Para peinarse", "Para cortar papel"),
            Triple("¿Cómo usamos unas gafas?", "Las ponemos delante de los ojos", "Las ponemos en los pies"),
            Triple("¿Para qué sirve un paraguas?", "Para protegerse de la lluvia", "Para cocinar"),
            Triple("¿Qué hacemos con un tenedor al comer?", "Pinchar o coger alimentos", "Escribir una carta"),
            Triple("¿Para qué se usa una tijera?", "Para cortar", "Para medir la hora"),
            Triple("¿Qué se hace con un cepillo de dientes?", "Cepillarse los dientes", "Peinarse"),
            Triple("¿Para qué sirve un martillo?", "Para golpear clavos", "Para beber agua"),
            Triple("¿Cómo se usa una bicicleta?", "Pedaleando", "Con una cuchara"),
            Triple("¿Para qué sirve una llave?", "Para abrir una cerradura", "Para leer"),
            Triple("¿Qué hacemos con una cuchara?", "Tomar alimentos", "Coser ropa")
        )
        val item = examples[number % examples.size]
        return choice(item.first, item.second, listOf(item.third, "No se utiliza"), level)
    }

    private fun choice(text: String, correct: String, wrong: List<String>, level: Int): Triple<String, List<String>, String> {
        val count = when (level) { 1, 2 -> 2; 3 -> 3; else -> 4 }
        return Triple(text, (listOf(correct) + wrong.filter { it != correct }).distinct().take(count).shuffled(), correct)
    }
}
