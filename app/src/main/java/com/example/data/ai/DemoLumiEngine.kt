package com.example.data.ai

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.random.Random

/**
 * Mode démonstration honnête : réponses préprogrammées hors ligne.
 * Ne prétend jamais être une véritable intelligence artificielle connectée.
 */
class DemoLumiEngine {
    private var lastIndexByBucket = mutableMapOf<String, Int>()

    fun streamReply(
        userMessage: String,
        visitorName: String
    ): Flow<String> = flow {
        val reply = composeReply(userMessage, visitorName)
        delay(360)
        // Effet d'écriture progressif fluide sans mentir sur la nature démo du moteur
        val words = reply.split(" ")
        for ((index, word) in words.withIndex()) {
            val token = if (index == 0) word else " $word"
            emit(token)
            delay(Random.nextLong(22, 48))
        }
    }

    fun extractPossibleName(text: String): String? {
        val patterns = listOf(
            Regex("""(?i)\bje m['’]appelle\s+([A-Za-zÀ-ÿ-]{2,24})"""),
            Regex("""(?i)\bmon pr[ée]nom est\s+([A-Za-zÀ-ÿ-]{2,24})"""),
            Regex("""(?i)\bmoi c['’]est\s+([A-Za-zÀ-ÿ-]{2,24})""")
        )
        for (regex in patterns) {
            val match = regex.find(text)
            val candidate = match?.groupValues?.getOrNull(1)?.trim()
            if (!candidate.isNullOrBlank()) {
                return candidate.replaceFirstChar { it.uppercase() }
            }
        }
        return null
    }

    private fun composeReply(rawInput: String, visitorName: String): String {
        val text = rawInput.lowercase().trim()
        val nameSuffix = if (visitorName.isNotBlank()) ", $visitorName" else ""

        return when {
            text.contains("vraie ia") || text.contains("intelligence artificielle") ||
                text.contains("es-tu réel") || text.contains("es tu reel") ||
                text.contains("demo") || text.contains("démo") ->
                "Pour être tout à fait transparent$nameSuffix : en ce moment je tourne en mode démonstration avec des réponses préprogrammées, ce n’est pas encore une vraie IA ! Pour discuter librement avec mon vrai esprit bavard, ouvre les Paramètres et connecte Ollama sur ton PC ou une clé API compatible OpenAI."

            text.contains("surveill") || text.contains("espion") ||
                text.contains("caméra") || text.contains("camera") ||
                text.contains("téléphone") || text.contains("mot de passe") ->
                "Oh là là, pas du tout$nameSuffix ! Je suis un personnage de conte fictif, blotti dans mon atelier imaginaire. Je n’ai absolument aucun accès à ton téléphone, tes fichiers ou la vie privée de qui que ce soit. Ici, la seule chose qu’on surveille, c’est la cuisson des biscuits de Biscotto !"

            text.contains("histoire") || text.contains("conte") ->
                pick(
                    "story",
                    listOf(
                        "Installe-toi bien$nameSuffix… L’hiver dernier, Pippin a voulu tester un traîneau à voile pendant une aurore boréale. Résultat ? Il a décollé avec deux sacs de guirlandes et a fini perché sur le grand sapin de la place, persuadé d’avoir découvert une nouvelle planète brillante ! On a mis trois heures à le descendre avec une échelle en sucre d’orge.",
                        "Voici un vieux chuchoneige de Frimousse$nameSuffix : il paraît qu’au fond de la Bibliothèque de Givre vit une boîte à musique qui ne joue qu’une seule note par an. Chaque fois qu’elle résonne, les flocons du village tombent à l’envers pendant dix secondes… Juste le temps de faire rire les apprentis lutins !",
                        "Connais-tu l’histoire du rouage timide$nameSuffix ? Cléotte en avait fabriqué un en laiton si poli qu’il rougissait à chaque étincelle. Je lui ai peint un minuscule sourire dessus, et depuis il fait tourner toute la Grande Horloge sans jamais prendre un seul retard. Givrolé, non ?"
                    )
                )

            text.contains("village") || text.contains("passe-t-il") ||
                text.contains("nouvelles") || text.contains("atelier") ->
                pick(
                    "village",
                    listOf(
                        "En ce moment au village$nameSuffix, c’est l’effervescence ! Biscotto a tenté un chocolat à la cannelle fumée qui sent si bon que même les rennes reniflent par la fenêtre. Cléotte râle parce que j’ai encore égaré ma clé de douze… mais je parie qu’elle est juste sous mon bonnet !",
                        "Les aurores sont émeraude et or ce soir$nameSuffix ! Au Pont de Givre, on vient de rallumer la 9e lanterne qui clignotait, et Frimousse prépare une lecture au coin du feu dans la Bibliothèque de Givre. Bref, une nuit parfaite pour un croustiflan chaud !",
                        "Dernière nouvelle de l’atelier$nameSuffix : Pippin a essayé de remplacer un grelot par un mini-klaxon de fête foraine. Cléotte lui a donné 48 engrenages à polir en échange… mais ça a beaucoup fait rire tout le village !"
                    )
                )

            text.contains("lutin") && (text.contains("langue") || text.contains("mot") ||
                text.contains("parle") || text.contains("dico") || text.contains("dictionnaire")) ->
                pick(
                    "elflang",
                    listOf(
                        "En Flink-Lutin, on dit « Flinka ! » pour salut, « Brillou » pour étoile ou lumière, et « Givrolé » quand quelque chose est vraiment génial ! Tu peux découvrir tout le dictionnaire dans l’onglet Village.",
                        "Retiens celui-ci$nameSuffix : « Zoubi-clou ! » Ça veut dire « zut, petite catastrophe rigolote », très utile quand on renverse un pot de paillettes dorées sur son établi. Et « Mielneige » veut dire merci du cœur !",
                        "Mon expression préférée en Flink-Lutin ? « Tictac-bon, brillou ami ! » — ça veut dire « À bientôt, lumineux ami ! » Tu peux t’entraîner dans notre Dictionnaire lutin juste à côté."
                    )
                )

            text.contains("je m'appelle") || text.contains("je m’appelle") ||
                text.contains("mon prénom est") || text.contains("moi c'est") || text.contains("moi c’est") -> {
                val found = extractPossibleName(rawInput) ?: visitorName
                if (found.isNotBlank()) {
                    "Mielneige, $found ! Je note précieusement ton prénom dans ma mémoire locale de l’atelier. Enchanté ! Que puis-je te raconter ce soir ?"
                } else {
                    "Flinka ! Ravi de faire ta connaissance dans l’atelier."
                }
            }

            Regex("""\b(slt|salut|bonjour|bonsoir|coucou|hello|yo|wesh|cv|ça va|ca va)\b""").containsMatchIn(text) ->
                pick(
                    "greet",
                    listOf(
                        "Flinka$nameSuffix ! Moi ça va de façon totalement givrolée ! J’ai la tasse chaude à côté du clavier et mes clochettes bien accordées. Et toi, comment se passe ta journée ? (Petit rappel : mode démo actif.)",
                        "Coucou$nameSuffix ! Quel plaisir d’entendre quelqu’un toquer à l’atelier ! Raconte-moi, tu veux une histoire de Noël, des nouvelles du village ou un mot de Flink-Lutin ?",
                        "Bonsoir$nameSuffix ! Tiens, prends une chaise près de la lanterne. En mode démonstration je connais mes histoires par cœur, et dès que tu connectes Ollama ou une API je peux bavarder sur absolument tout !"
                    )
                )

            text.contains("merci") || text.contains("mielneige") ->
                "Mielneige à toi$nameSuffix ! Ça me fait tinter la clochette du bonnet rien que de te lire."

            text.contains("mission") || text.contains("tâche") || text.contains("collègue") || text.contains("cleotte") || text.contains("biscotto") ->
                "Mon carnet de missions déborde$nameSuffix ! Entre huiler la Grande Horloge sans réveiller Cléotte et goûter le chocolat épicé de Biscotto, je n’arrête pas. Va faire un tour dans l’onglet Village pour cocher mes missions du jour avec moi !"

            text.contains("ollama") || text.contains("api") || text.contains("config") ->
                "Pour m’offrir une vraie intelligence artificielle$nameSuffix, ouvre les Paramètres (icône engrenage). Tu peux choisir Ollama sur ton PC Windows (sur le même Wi-Fi, avec l’IP du PC comme http://192.168.1.25:11434 et OLLAMA_HOST=0.0.0.0), ou saisir une clé API compatible OpenAI."

            else ->
                pick(
                    "fallback",
                    listOf(
                        "Haha, j’adore ta question$nameSuffix ! Je suis actuellement en mode démonstration (réponses préprogrammées, sans vraie IA connectée), donc je ne peux pas improviser librement sur ce sujet précis. En revanche, demande-moi une histoire, des nouvelles du village ou un mot de Flink-Lutin — ou connecte Ollama / une API dans les Paramètres pour libérer toute ma verve !",
                        "Mmm, ma clochette a fait un drôle de tintement$nameSuffix ! Comme je suis en mode démonstration hors ligne (pas une vraie IA), j’ai un carnet de réponses limité. Essaie « Raconte-moi une histoire », « Que se passe-t-il au village ? », ou connecte ton moteur IA dans les Paramètres !",
                        "Clochevif comme remarque$nameSuffix ! Pour vraiment approfondir ce sujet avec toi sans réponse préprogrammée, branche Ollama local ou une clé API dans les Paramètres. En attendant, je peux te parler du village, de mes collègues ou du Flink-Lutin !"
                    )
                )
        }
    }

    private fun pick(bucket: String, options: List<String>): String {
        val last = lastIndexByBucket[bucket] ?: -1
        var next = Random.nextInt(options.size)
        if (options.size > 1 && next == last) {
            next = (next + 1) % options.size
        }
        lastIndexByBucket[bucket] = next
        return options[next]
    }
}
