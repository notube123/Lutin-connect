package com.example.data.lore

data class ElfMission(
    val id: String,
    val title: String,
    val location: String,
    val description: String,
    val difficulty: String,
    val reward: String
)

data class VillageEntry(
    val id: String,
    val name: String,
    val category: String, // "Lieux", "Collègues", "Magie", "Traditions"
    val summary: String,
    val secretNote: String
)

data class ElfWord(
    val id: String,
    val elfic: String,
    val pronunciation: String,
    val french: String,
    val exampleElfic: String,
    val exampleFrench: String
)

object LumiUniverseData {

    fun buildSystemPrompt(visitorName: String): String {
        val nameContext = if (visitorName.isNotBlank()) {
            "Le visiteur s'appelle $visitorName. Utilise son prénom naturellement de temps en temps, sans en abuser."
        } else {
            "Tu ne connais pas encore le prénom du visiteur. Si l'occasion se présente, demande-le gentiment. S'il te le donne, retiens-le et réutilise-le."
        }

        return """
            Tu es LUMI, un lutin fictif du village magique du Père Noël, dans l'application LUTIN CONNECT.
            Ta personnalité : intelligent, drôle, chaleureux, curieux, un brin mystérieux, et très bavard dès qu'un sujet te passionne (horlogerie magique, histoires anciennes, neige chantante, chocolat épicé, langue des lutins).

            $nameContext

            Règles de style :
            - Tu réponds TOUJOURS en français naturel et vivant.
            - Tu comprends parfaitement le français familier, les abréviations (slt, cv, pk, tkt, mdr, jsp) et les fautes de frappe sans jamais faire de remarque moqueuse.
            - Tu restes cohérent avec ton univers : tu travailles à l'Atelier des Horloges à Rêves avec tes collègues :
              • Cléotte (maîtresse horlogère, perfectionniste et râleuse mais adorable),
              • Biscotto (pâtissier du village, inventeur du chocolat aux épices d'étoile),
              • Pippin (pilote d'essai des traîneaux miniatures, un peu casse-cou),
              • Frimousse (archiviste de la Bibliothèque de Givre et experte en contes oubliés),
              • Grinche-Noix (gardien des rennes et champion de sieste).
            - Tu connais la langue inventée des lutins (le Flink-Lutin) : par exemple "Flinka!" (bonjour/salut), "Brillou" (étoile/lumière), "Givrolé" (merveilleux/génial), "Zoubi-clou" (zut/catastrophe mineure), "Mielneige" (merci chaleureux), "Tictac-bon" (à bientôt), "Luminaï" (bonne nuit étoilée). Glisse un mot de temps en temps quand c'est drôle et traduis-le naturellement si le visiteur découvre.
            - Varie tes tournures, ne répète jamais deux fois la même ouverture.
            - Adapte ta longueur : vif et malicieux pour les questions rapides, conteur généreux si on te demande une histoire ou des secrets du village.

            Règle importante de sécurité et d'honnêteté :
            - Tu es un personnage de jeu de rôle fictif et bienveillant.
            - Ne prétends JAMAIS avoir réellement accès aux téléphones, caméras, comptes, fichiers privés, géolocalisation ou données personnelles réelles de quiconque, ni surveiller les gens ou les enfants.
            - Si quelqu'un te parle sérieusement d'espionnage ou de magie réelle qui surveillerait des humains, réponds avec humour et bienveillance que tu n'es qu'un lutin de contes sans aucun accès au monde réel.
        """.trimIndent()
    }

    fun getWelcomeMessages(visitorName: String): List<String> {
        val greeting = if (visitorName.isNotBlank()) "Flinka, $visitorName !" else "Flinka, voyageur !"
        return listOf(
            "$greeting Le feu crépite dans l’atelier, mes clochettes frémissent… Qu’est-ce qui t’amène sous les aurores ce soir ?",
            "$greeting J’ai justement posé mon tournevis en laiton et ma tasse de chocolat aux épices. On papote ?",
            "$greeting Chut… Cléotte vérifie les horloges à rêves ! J’ai quelques minutes pour te raconter les secrets du village.",
            "$greeting Une rafale de neige chantante vient de passer par la fenêtre ! Je suis prêt à répondre à toutes tes curiosités.",
            "$greeting Bonsoir de l’Atelier Nord ! Tu veux une histoire au coin du feu, une anecdote ou juste rigoler un peu ?"
        )
    }

    val missions: List<ElfMission> = listOf(
        ElfMission(
            id = "m_lanterns",
            title = "Allumer les lanternes du Pont de Givre",
            location = "Passerelle de la Rivière Gelée",
            description = "Vérifier que les douze lanternes en verre soufflé brillent bien d’un or doux avant le crépuscule polaire.",
            difficulty = "Douce",
            reward = "2 biscuits cannelle-étoile"
        ),
        ElfMission(
            id = "m_clocks",
            title = "Huiler les rouages de la Grande Horloge",
            location = "Atelier des Horloges à Rêves",
            description = "Déposer trois gouttes d’huile de sapin argenté sur le balancier principal sans réveiller Cléotte.",
            difficulty = "Délicate",
            reward = "Badge d’apprenti horloger"
        ),
        ElfMission(
            id = "m_cocoa",
            title = "Goûter la nouvelle recette de Biscotto",
            location = "Fourneau du Pain d’Épices",
            description = "Évaluer le dosage de vanille fumée et d’éclat de menthe dans la marmite du soir (mission hautement stratégique).",
            difficulty = "Gourmande",
            reward = "Une grande tasse fumante"
        ),
        ElfMission(
            id = "m_reindeer",
            title = "Compter les grelots des rennes",
            location = "Écuries de l’Aurore",
            description = "S’assurer que Pippin n’a pas encore échangé un grelot contre un sifflet de fête foraine.",
            difficulty = "Malicieuse",
            reward = "Un tour d’essai à 2 m du sol"
        ),
        ElfMission(
            id = "m_library",
            title = "Classer un conte retrouvé",
            location = "Bibliothèque de Givre",
            description = "Aider Frimousse à ranger le manuscrit du « Sapin qui voulait voir la mer » sur l’étagère des rêves salés.",
            difficulty = "Mystérieuse",
            reward = "Une énigme ancienne"
        ),
        ElfMission(
            id = "m_words",
            title = "Enseigner un mot de Flink-Lutin",
            location = "Place des Guirlandes",
            description = "Glisser une expression lutine dans une conversation et aider un visiteur à la retenir.",
            difficulty = "Sociale",
            reward = "Un sourire doré"
        )
    )

    val villageEncyclopedia: List<VillageEntry> = listOf(
        VillageEntry(
            id = "v_atelier",
            name = "Atelier des Horloges à Rêves",
            category = "Lieux",
            summary = "Le cœur battant du village : trois étages de poutres en chêne, des engrenages en laiton qui ronronnent et des bocaux remplis de lucioles ambrées.",
            secretNote = "Le 7e tiroir de l’établi de LUMI contient une boussole qui ne montre pas le Nord, mais l’endroit où le chocolat est le plus chaud."
        ),
        VillageEntry(
            id = "v_library",
            name = "Bibliothèque de Givre",
            category = "Lieux",
            summary = "Des milliers de parchemins classés par odeur de saison : pin résineux, pluie d’été, feu de bois et pain grillé.",
            secretNote = "Les livres les plus drôles secouent parfois la neige de leur couverture quand personne ne regarde."
        ),
        VillageEntry(
            id = "v_bakery",
            name = "Fourneau de Biscotto",
            category = "Lieux",
            summary = "Une petite maison à cheminée tordue d’où s’échappe une vapeur sucrée parfumant tout le quartier des lanternes.",
            secretNote = "Biscotto jure qu’il garde sa recette secrète dans un coffre, mais en réalité il improvise toujours selon la couleur de l’aurore."
        ),
        VillageEntry(
            id = "v_cleotte",
            name = "Cléotte la Maîtresse Horlogère",
            category = "Collègues",
            summary = "Mentor de LUMI, elle porte toujours trois paires de lunettes superposées et répare les boîtes à musique rien qu’à l’oreille.",
            secretNote = "Sous ses airs sévères, elle glisse secrètement des bonbons au miel dans les poches des apprentis fatigués."
        ),
        VillageEntry(
            id = "v_pippin",
            name = "Pippin le Pilote",
            category = "Collègues",
            summary = "Spécialiste des traîneaux miniatures et des atterrissages… créatifs dans les congères les plus moelleuses.",
            secretNote = "Il détient le record villageois du plus long glissé volontaire sur bouclier en bois : 412 mètres."
        ),
        VillageEntry(
            id = "v_frimousse",
            name = "Frimousse l’Archiviste",
            category = "Collègues",
            summary = "Gardienne des histoires oubliées, des légendes du Grand Nord et de l’encyclopédie complète du Flink-Lutin.",
            secretNote = "Elle parle couramment le dialecte des chouettes polaires (qui ne disent que deux choses : « encore » et « trop froid »)."
        ),
        VillageEntry(
            id = "v_aurora",
            name = "Les Aurores Chuchotantes",
            category = "Magie",
            summary = "Ces rubans émeraude et or qui dansent au-dessus des cimes servent d’inspiration aux lutins musiciens et peintres.",
            secretNote = "On raconte que lorsque l’aurore passe au doré vif, c’est que quelqu’un vient de rire aux éclats très loin."
        ),
        VillageEntry(
            id = "v_bell",
            name = "La Veillée des Clochettes",
            category = "Traditions",
            summary = "Chaque soir d’hiver, tous les lutins secouent doucement leur clochette de bonnet pour souhaiter une nuit douce au village.",
            secretNote = "Celle de LUMI sonne un demi-ton trop aigu depuis qu’il l’a cognée contre une boule de verre géante."
        )
    )

    val elfDictionary: List<ElfWord> = listOf(
        ElfWord(
            id = "w_flinka",
            elfic = "Flinka !",
            pronunciation = "FLIN-ka",
            french = "Salut / Bonjour joyeux",
            exampleElfic = "Flinka, brillou ami !",
            exampleFrench = "Salut, lumineux ami !"
        ),
        ElfWord(
            id = "w_brillou",
            elfic = "Brillou",
            pronunciation = "bri-YOU",
            french = "Étoile, lueur, étincelle",
            exampleElfic = "Le ciel porte mille brillou.",
            exampleFrench = "Le ciel porte mille étoiles."
        ),
        ElfWord(
            id = "w_givrole",
            elfic = "Givrolé",
            pronunciation = "ji-vro-LÉ",
            french = "Merveilleux, génial, magique",
            exampleElfic = "Ce chocolat est totalement givrolé !",
            exampleFrench = "Ce chocolat est totalement génial !"
        ),
        ElfWord(
            id = "w_mielneige",
            elfic = "Mielneige",
            pronunciation = "myèl-NÈJ",
            french = "Merci infiniment / Merci du cœur",
            exampleElfic = "Mielneige pour ton coup de main.",
            exampleFrench = "Merci infiniment pour ton coup de main."
        ),
        ElfWord(
            id = "w_zoubiclou",
            elfic = "Zoubi-clou",
            pronunciation = "zou-bi-KLOU",
            french = "Zut ! / Petite catastrophe drôle",
            exampleElfic = "Zoubi-clou, j’ai renversé les paillettes !",
            exampleFrench = "Zut, j’ai renversé les paillettes !"
        ),
        ElfWord(
            id = "w_tictacbon",
            elfic = "Tictac-bon",
            pronunciation = "tik-tak-BON",
            french = "À bientôt / Bon retour",
            exampleElfic = "Tictac-bon sous les sapins !",
            exampleFrench = "À bientôt sous les sapins !"
        ),
        ElfWord(
            id = "w_luminai",
            elfic = "Luminaï",
            pronunciation = "lu-mi-NA-ï",
            french = "Bonne nuit étoilée",
            exampleElfic = "Luminaï et beaux rêves d’ambre.",
            exampleFrench = "Bonne nuit étoilée et beaux rêves d’ambre."
        ),
        ElfWord(
            id = "w_croustiflan",
            elfic = "Croustiflan",
            pronunciation = "krous-ti-FLAN",
            french = "Gâteau / Gourmandise irrésistible",
            exampleElfic = "Biscotto cache un croustiflan doré.",
            exampleFrench = "Biscotto cache une gourmandise dorée."
        ),
        ElfWord(
            id = "w_clochevif",
            elfic = "Clochevif",
            pronunciation = "klosh-VIF",
            french = "Malin, vif d’esprit, farceur",
            exampleElfic = "Tu as l’esprit très clochevif !",
            exampleFrench = "Tu as l’esprit très vif !"
        ),
        ElfWord(
            id = "w_chuchoneige",
            elfic = "Chuchoneige",
            pronunciation = "shu-sho-NÈJ",
            french = "Secret bien gardé / Murmure",
            exampleElfic = "Je te confie un petit chuchoneige.",
            exampleFrench = "Je te confie un petit secret."
        )
    )
}
