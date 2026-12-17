package com.example.ui.components

import androidx.compose.ui.graphics.Color
import com.example.model.TileType

/**
 * 24x24 SNES Chrono Trigger (Style 4) Overworld Tile Grids & Hue-Shifted Palettes.
 * Pre-compiled once into cached ImageBitmaps by WorldMapCanvas for 60fps nearest-neighbor rendering.
 */
internal object WorldTileMatrices {

    val palette: Map<Char, Color> = mapOf(
        // Grass & Foliage
        'g' to Color(0xFF1D542C), // deep grass shadow
        'G' to Color(0xFF2D7840), // grass mid
        'l' to Color(0xFF4CA350), // grass light
        'L' to Color(0xFF83D962), // sunlit blade
        'f' to Color(0xFF0C2416), // forest deep outline
        'F' to Color(0xFF174A2B), // forest dark canopy
        'v' to Color(0xFF2B7A41), // forest mid leaf
        'V' to Color(0xFF62C456), // forest bright crown
        // Wildflowers
        'y' to Color(0xFFFDE047),
        'r' to Color(0xFFFB7185),
        // Wood & Earth
        'b' to Color(0xFF3E2212), // dark bark / outline
        'B' to Color(0xFF6E4024), // warm timber / trunk
        'k' to Color(0xFFB36D3B), // sunlit bridge plank
        // Mountain Rock & Snow
        'm' to Color(0xFF1E1624), // cliff dark outline
        'M' to Color(0xFF4B3A44), // rock deep shadow
        'R' to Color(0xFF7D6258), // rock mid
        's' to Color(0xFF93C5FD), // snow shadow
        'S' to Color(0xFFF8FAFC), // crisp snow
        // Water & Foam
        'w' to Color(0xFF103B7D), // deep sea
        'W' to Color(0xFF1B5BB0), // ocean mid
        'u' to Color(0xFF3898EC), // wave crest
        'U' to Color(0xFFA6ECFF), // shimmer / foam
        // Desert Sand
        'd' to Color(0xFFB36222),
        'D' to Color(0xFFD98738),
        'e' to Color(0xFFF5BC66),
        // Stone / Town / Shrine / Citadel
        'x' to Color(0xFF140F22), // dark stone outline
        't' to Color(0xFF475569), // slate shadow
        'T' to Color(0xFF94A3B8), // stone mid
        'i' to Color(0xFFE2E8F0), // marble highlight
        'p' to Color(0xFF991B1B), // town roof dark red
        'P' to Color(0xFFEF4444), // town roof bright red
        'c' to Color(0xFF0284C7), // crystal deep cyan
        'C' to Color(0xFF3CE8FF), // crystal bright cyan
        'a' to Color(0xFF3B0764), // dark citadel stone
        'A' to Color(0xFF6D28D9), // citadel violet trim
        'o' to Color(0xFFFACC15)  // lantern / torch gold
    )

    val mountainPalette: Map<Char, Color> = palette + mapOf(
        'r' to Color(0xFFB59578) // sunlit cliff face highlight
    )

    val grassA = listOf(
        "GGGGGGGGgGGGGGGGGGGGGGGG",
        "GlLGGGGGGGGGGGGGGgGGGGGG",
        "GlGGGGGGGGGlGGGGGGGGGGGG",
        "GGGGgGGGGGGlLGGGGGGGGgGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG",
        "GGGlLGGGGGGGGgGGGGGlGGGG",
        "GGGlGGGGGGGGGGGGGGGlLGGG",
        "GGGGGGgGGGGGGGGGGGGGGGGG",
        "GGGGGGGGGGGlLGGGGGGGGGGG",
        "GGGGGGGGGGGlGGGGgGGGGGGG",
        "GGgGGGGGGGGGGGGGGGGGlGGG",
        "GGGGGGGGGGGGGGGGGGGlLGGG",
        "GGGGGlLGGGGgGGGGGGGGGGGG",
        "GGGGGlGGGGGGGGGGGGGGGGGG",
        "GGGGGGGGGGGGGGGlGGGGgGGG",
        "GGGGgGGGGGGGGGGlLGGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG",
        "GGlGGGGGGgGGGGGGGGGlGGGG",
        "GGlLGGGGGGGGGGgGGGGlLGGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG",
        "GGGGGGGlLGGGGGGGGGGGGgGG",
        "GGGGGGGlGGGGgGGGGGGGGGGG",
        "GGgGGGGGGGGGGGGGlLGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG"
    )

    val grassB = listOf(
        "GGGGGGGGGGGGgGGGGGGGGGGG",
        "GGGGGlLGGGGGGGGGGGGGlGGG",
        "GGGGGlGGGGyGGGGGGGGGlLGG",
        "GGgGGGGGGGGGGGGGGGGGGGGG",
        "GGGGGGGGGGGGGlGGGGgGGGGG",
        "GGlGGGGGGGGGlLGGGGGGGGGG",
        "GGlLGGGGGGGGGGGGGGGGyGGG",
        "GGGGGGGgGGGGGGGGGGGGGGGG",
        "GGGGGGGGGGGGlGGGGGGgGGGG",
        "GGGGgGGGGGGlLGGGGGGGGGGG",
        "GGGGGGGGGGGGGGGGGlLGGGGG",
        "GGGlLGGGGGGGGgGGGlGGGGGG",
        "GGGlGGGrGGGGGGGGGGGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGgGGG",
        "GGGGGGGGgGGGGGGGlGGGGGGG",
        "GGGGGGGGGGGGGGGlLGGGGGGG",
        "GGlLGGGGGGGGGGGGGGGGGGGG",
        "GGlGGGGGGgGGGGGGGrGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGgGGG",
        "GGGGGlGGGGGGGGGlGGGGGGGG",
        "GGGGGlLGGGGgGGGlLGGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG",
        "GGGGGGGGgGGGGGGGGGGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG"
    )

    val forest = listOf(
        "GGGfffffGGGGGGGGfffffGGG",
        "GGfVVVvvfGGGGGGfVVVvvfGG",
        "GfVVvvvvFfGGGGfVVvvvvFfG",
        "fVVvvFFFFFfGGfVVvvFFFFFf",
        "fVvvFFfVVvfGGfVvvFFfVVvf",
        "fFFFFfVVvvvfFfFFFFfVVvvf",
        "GfFFfVVvvvvFffFFffVVvvfG",
        "GGfffVvvFFFFFffffVVvvffG",
        "GGfBBfFFFFbfFFBBffFFffGG",
        "GGfBBffbbffGGfBBfGGGGGGG",
        "GGfBBfVVvvffGfBBfGGGffff",
        "GfffVVVvvvvfffffGGGfVVvf",
        "fVVVVvvvvvFFFfGGGGfVVvFf",
        "fVVvvFFFFFFFffGGGfVvvFFf",
        "fVvvFFfFFbbffGGGGfFFFFff",
        "fFFFFfBBBBfGGGGGGGfBBfGG",
        "GfFFffBBBBfGGGGGGGfBBfGG",
        "GGfffGffffGGGGGGGGfBBfGG",
        "GGGGGGGGGGGGGGGGGffffffG",
        "GGfffffGGGGGGGGGGGGGGGGG",
        "GfVVVvvfGGGGgGGGGGGGGGGG",
        "fVVvvFFFfGGGGGGGGGGGGGGG",
        "GfFFbFFfGGGGGGGGGGGGGGGG",
        "GGffBBfGGGGGGGGGGGGGGGGG"
    )

    val mountain = listOf(
        "MMMMMMMMmmSSSSmmMMMMMMMM",
        "MMMMMMMmSSSSSSSSmMMMMMMM",
        "MMMMMMmSSSSssSSSSmMMMMMM",
        "MMMMMmSSssSSSssSSSmMMMMM",
        "MMMMmrrSSSssRRRssRrmMMMM",
        "MMMmrrrRmMRRRRRRmRRrmMMM",
        "MMmrRRRRmMMRRRRmMRRRrmMM",
        "MmrrRRRrmSSmRRRmMMRRRmmM",
        "mrRRRRRmSSSSmRmMRRrrRRRm",
        "mrrRRRmSSSSssmmRRrRRRRRm",
        "mRRRRRmSSssRmMRRrrRRRrmM",
        "mrRRRmrrrrRRmMRRrRRRRmMM",
        "mRRRrmrRRRRRmMMMRRRRmMMM",
        "mRRmrrRRRRmRMmMRRRRrmMMM",
        "mRrmrRRRRmMRRmMRRRrmMMMM",
        "mmrrRRRRmMMRRRmRRRmmSSmM",
        "mrrRRRRmMMMMRRmRRrmSSSSm",
        "mrRRRRmMMMMMRRmRrmSSssRm",
        "mRRRRmmMMMRRRRmRmrRRRRRm",
        "mRRRmmMMMRRRRRmmRRRRRRRm",
        "mRRRmMMMRRRRRRmMRRRRRRRm",
        "mRRmMMMRRRRRRRmMRRRRRRMm",
        "mmRmMMmRRRRRRRmMRRMMMMmm",
        "mmmmmmmmmmmmmmmmmmmmmmmm"
    )

    val waterA = listOf(
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "WWuUUuWWWWWWWWWWWWWWWWWW",
        "WWWWWWWWWWwWWWWWWWWWWWWW",
        "WWWWWWWWWWWWWWWWuUUuWWWW",
        "WwWWWWWWWWWWWWWWWWWWWWWW",
        "WWWWWWWWuUUUuWWWWWWWWWWW",
        "WWWWWWWWWWWWWWWWWWwWWWWW",
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "WWWwWWWWWWWWWWWWWWWWWWWW",
        "WWWWWWuUUuuWWWWWWwWWWWWW",
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "WWWWWWWWWWWWWWuUUuWWWWWW",
        "WWWWWwWWWWWWWWWWWWWWWWWW",
        "WWWWWWWWWWWWWWWWWWWWWwWW",
        "WWuUUuWWWWWWWWWWWWWWWWWW",
        "WWWWWWWWWWWWwWWWWWWWWWWW",
        "WWWWWWWWWWWWWWWWWWuUUuWW",
        "WwWWWWWWWWWWWWWWWWWWWWWW",
        "WWWWWWWWuUUuWWWWWWwWWWWW",
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "WWWWwWWWWWWWWWWWWWWWWWWW",
        "WWWWWWWWWWWWWWuUUuWWWWWW",
        "WWWWWWWWWWWWWWWWWWWWwWWW",
        "WWWWWWWWWWWWWWWWWWWWWWWW"
    )

    val waterB = listOf(
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "WWWWuUUuWWWWWWWWWWWWWWWW",
        "WWWWWWWWWWWWwWWWWWWWWWWW",
        "WWWWWWWWWWWWWWWWWWuUUuWW",
        "WWwWWWWWWWWWWWWWWWWWWWWW",
        "WWWWWWWWWWuUUUuWWWWWWWWW",
        "WWWWWWWWWWWWWWWWWWWWwWWW",
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "WWWWwWWWWWWWWWWWWWWWWWWW",
        "WWWWWWWWuUUuuWWWWWWwWWWW",
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "uUWWWWWWWWWWWWWWuUUuWWWW",
        "WWWWWWWwWWWWWWWWWWWWWWWW",
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "WWWWuUUuWWWWwWWWWWWWWWWW",
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "WWWWWWWWWWWWWWWWWWWWuUUu",
        "WWwWWWWWWWWWWWWWWWWWWWWW",
        "WWWWWWWWWWuUUuWWWWWWwWWW",
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "WWWWWWwWWWWWWWWWWWWWWWWW",
        "WWWWWWWWWWWWWWWWuUUuWWWW",
        "WWWWWWWWWWWWWWWWWWWWWWwW",
        "WWWWWWWWWWWWWWWWWWWWWWWW"
    )

    val sand = listOf(
        "DDDDDDDDDDDDDDDDDDDDDDDD",
        "DeeeeDDDDDDDDDDDDDDDDDDD",
        "DDDdddDDDDDDeeeeeDDDDDDD",
        "DDDDDDDDDDDDDDddddDDDDDD",
        "DDDDDeeeeDDDDDDDDDDDDDDD",
        "DDDDDDDdddDDDDDDDDDDDDDD",
        "DDDDDDDDDDDDDDDDDeeeeDDD",
        "DeeDDDDDDDDDDDDDDDdddDDD",
        "DDddDDDDDDDDDDDDDDDDDDDD",
        "DDDDDDDDeeeeeDDDDDDDDDDD",
        "DDDDDDDDDDddddDDDDfDDDDD",
        "DDDDDDDDDDDDDDDDDfVfDDDD",
        "DDeeeeDDDDDDDDDDDfVfDDDD",
        "DDDDdddDDDDDDDDDfVvVfDDD",
        "DDDDDDDDDDDDDDDDDfVfDDDD",
        "DDDDDDDDDDDeeeeDDDfDDDDD",
        "DDDDDDDDDDDDdddDDDDDDDDD",
        "DeeeeDDDDDDDDDDDDDDDDDDD",
        "DDDdddDDDDDDDDDeeeeDDDDD",
        "DDDDDDDDDDDDDDDDdddDDDDD",
        "DDDDDDeeeeDDDDDDDDDDDDDD",
        "DDDDDDDdddDDDDDDDDDDDDDD",
        "DDDDDDDDDDDDDDDDDDDDDDDD",
        "DDDDDDDDDDDDDDDDDDDDDDDD"
    )

    val snow = listOf(
        "SSSSSSSSSSSSSSSSSSSSSSSS",
        "SSsssSSSSSSSSSSSSSSSSSSS",
        "SSSSSSSSSSSSSSsssSSSSSSS",
        "SSSSSUSSSSSSSSSSSSSSSSSS",
        "SSSSSSSSSSSSSsSSSSSSSSSS",
        "SSSSSsssSSSSSSSSSSSSSSSS",
        "SSSSSSSSSSSSSSSSSSSUSSSS",
        "SsSSSSSSSSSSSSSSSSssssSS",
        "SSSSSSSSSSSSsssSSSSSSSSS",
        "SSSSSSSSSSsssSSSSSSSSSSS",
        "SSSSSSSSSSSSSSSSSSSSSSSS",
        "SSsssSSSSSSSSSsSSSSSSSSS",
        "SSSSSSSSSSSSSSSSSSSSSSSS",
        "SSSSSSSUSSSSSSsssSSSSSSS",
        "SSSSSSSSSSSSSSSSSSSSSSSS",
        "SSSSSSSSSSsssSSSSSSSSSSS",
        "SSSSsSSSSSSSSSSSSSSSSSSS",
        "SSSSSSSSSSSSSSSSUSSSSSSS",
        "SSSSSSSSSSSSSSsssSSSSSSS",
        "SSSsssSSSSSSSSSSSSSSSSSS",
        "SSSSSSSSSSSSSSSSsSSSSSSS",
        "SSSSSSSSSSSSSSSSSSSSSSSS",
        "SSSSSSSSSSSSSSSSSSSSSSSS",
        "SSSSSSSSSSSSSSSSSSSSSSSS"
    )

    val bridge = listOf(
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "WWuUUuWWWWWWWWuUUuWWWWWW",
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "bbbbbbbbbbbbbbbbbbbbbbbb",
        "bBBBBBBBBBBBBBBBBBBBBBBb",
        "bkkkBkkkBkkkBkkkBkkkBkkb",
        "bBBBBBBBBBBBBBBBBBBBBBBb",
        "bbbbbbbbbbbbbbbbbbbbbbbb",
        "bkkkBkkkBkkkBkkkBkkkBkkb",
        "bBBBBBBBBBBBBBBBBBBBBBBb",
        "bkkkBkkkBkkkBkkkBkkkBkkb",
        "bBBbBBBBbBBbBBBBbBBbBBBb",
        "bkkkBkkkBkkkBkkkBkkkBkkb",
        "bBBBBBBBBBBBBBBBBBBBBBBb",
        "bkkkBkkkBkkkBkkkBkkkBkkb",
        "bbbbbbbbbbbbbbbbbbbbbbbb",
        "bBBBBBBBBBBBBBBBBBBBBBBb",
        "bbbbbbbbbbbbbbbbbbbbbbbb",
        "wwwwwwwwwwwwwwwwwwwwwwww",
        "wwwwwwwwwwwwwwwwwwwwwwww",
        "WWwWWWWWWWWuUUuWWWWWWWWW",
        "WWWWWWWWWWWWWWWWWWwWWWWW",
        "WWWWWwWWWWWWWWWWWWWWWWWW",
        "WWWWWWWWWWWWWWWWWWWWWWWW"
    )

    val town = listOf(
        "GGGGxxxxGGGGGGGGxxxxGGGG",
        "GGGxPPPPxGGGGGGxPPPPxGGG",
        "GGxPPPPPPxGGGGxPPPPPPxGG",
        "GxPPPPPPPPxxxxPPPPPPPPxG",
        "GxPPppPPppPPPPppPPppPPxG",
        "GxppPPppPPppPPppPPppPPxG",
        "GxiiiiiiTTiiiiTTiiiiiixG",
        "GxiiooiiTTiiiiTTiiooiixG",
        "GxiiooiiTTbbbbTTiiooiixG",
        "GxiiiiiiTTbBBbTTiiiiiixG",
        "GxTTTTTTTxbBBbxTTTTTTTxG",
        "GxtTTTtTTxbBBbxTTtTTTtxG",
        "GxTiiTxTTxbBBbxTTxTiiTxG",
        "GxtTTxtTTxbbbbxTTxtTTtxG",
        "GxxxxxxxxxxxxxxxxxxxxxxG",
        "GGGGGGGGGTiiiiTGGGGGGGGG",
        "GGGGGGGGGTiiiiTGGGGGGGGG",
        "GGGGGGGGGTtTTtTGGGGGGGGG",
        "GGGGGGGGtTTTTTTtGGGGGGGG",
        "GGGGGGGGiiiiiiiiGGGGGGGG",
        "GGGGGGGGtTTTTTTtGGGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG"
    )

    val shrine = listOf(
        "GGGGxxxxxxxxCCCCCCCCxxxx",
        "GGGxCCCCCCCCxCUUUUCxCCCC",
        "GGGxCCccccCCxCUUUCCxCCcc",
        "GGGxCCCCCCCCxCCCCCCxCCCC",
        "GGGGxxxxxxxxCCCCCCCCxxxx",
        "GGGGxtiiiiixxCCCCCCxxiii",
        "GGGGxtiiiiixxCCCCCCxxiii",
        "GGGGxtTTiiixxxxxxxxxxiii",
        "GGGGxtTTiiixxCCCCCCxxiii",
        "GGGGxtTTiiixxCcUUcCxxiii",
        "GGGGxtTTiiixxCcCCcCxxiii",
        "GGGGxtTTiiixxxxxxxxxxiii",
        "GGGGxTTTTTTTTTTTTTTTTTTx",
        "GGGGxiiiiiiiiiiiiiiiiiix",
        "GGGGxTTTTTTTTTTTTTTTTTTx",
        "GGGGxxtTTTTTTTTTTTTTTtxx",
        "GGGGGxiiiiiiiiiiiiiiiixG",
        "GGGGGxtTTTTTTTTTTTTTTtxG",
        "GGGGGxiiiiiiiiiiiiiiiixG",
        "GGGGGxxxxxxxxxxxxxxxxxxG",
        "GGGGGGGGGGGTiiiiTGGGGGGG",
        "GGGGGGGGGGGTtTTtTGGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG"
    )

    val dungeon = listOf(
        "xxaaaaxxGGGGGGGGxxaaaaxx",
        "xAAAAAAxGGGGGGGGxAAAAAAx",
        "xaAAAAaxxxxxxxxxxaAAAAax",
        "xaaaaaaaxAAAAAAaxaaaaaax",
        "xaAAAAaaaAAAAAAaaaAAAAax",
        "xaAAooaaaAAAAAAaaaAAooax",
        "xaaaaaaAAAAAAAAAAaaaaaax",
        "xaaaAAAaPPPPPPPPaAAAaaax",
        "xaaaAAAaPppPPppPaAAAaaax",
        "xaaaaaaapPPppPPpaaaaaaax",
        "xaAAAAaapPPppPPpaAAAAaax",
        "xaaaaaaapPPppPPpaaaaaaax",
        "xaaaaaaappppppppaaaaaaax",
        "xxxxxxxxxxxxxxxxxxxxxxxx",
        "mmmmmmtTTTTTTTTTTtmmmmmm",
        "mmmmmmtTiiiiiiiiTtmmmmmm",
        "mmmmmmmTTTTTTTTTTmmmmmmm",
        "mmmmmmmmmmmmmmmmmmmmmmmm",
        "ggggggggtTTTTTTtgggggggg",
        "ggggggggtTiiiiTtgggggggg",
        "gggggggggggggggggggggggg",
        "GGGGGGGGGGGGGGGGGGGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG",
        "GGGGGGGGGGGGGGGGGGGGGGGG"
    )

    fun matrixFor(tile: TileType, animFrame: Int, hash: Int): List<String> = when (tile) {
        TileType.GRASS -> if (hash % 2 == 0) grassA else grassB
        TileType.FOREST -> forest
        TileType.MOUNTAIN -> mountain
        TileType.WATER -> if (animFrame % 2 == 0) waterA else waterB
        TileType.SAND -> sand
        TileType.SNOW -> snow
        TileType.BRIDGE -> bridge
        TileType.TOWN -> town
        TileType.SHRINE -> shrine
        TileType.DUNGEON -> dungeon
    }
}
