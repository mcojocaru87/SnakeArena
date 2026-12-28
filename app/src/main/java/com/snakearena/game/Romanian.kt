package com.snakearena.game

internal object Romanian {
    private val exact=mapOf(
        "COMFORT & BACKUP ›" to "CONFORT ȘI BACKUP ›","COMFORT & BACKUP" to "CONFORT ȘI BACKUP","EXPORT BACKUP ›" to "EXPORTĂ BACKUP ›","IMPORT BACKUP ›" to "IMPORTĂ BACKUP ›",
        "MUSIC: ON" to "MUZICĂ: DA","MUSIC: OFF" to "MUZICĂ: NU","BATTERY SAVER: ON" to "ECONOMIE BATERIE: DA","BATTERY SAVER: OFF" to "ECONOMIE BATERIE: NU",
        "BOOST SIDE: LEFT" to "BOOST: STÂNGA","BOOST SIDE: RIGHT" to "BOOST: DREAPTA","SENSITIVITY: HIGH" to "SENSIBILITATE: MARE","SENSITIVITY: NORMAL" to "SENSIBILITATE: NORMALĂ","SENSITIVITY: LOW" to "SENSIBILITATE: MICĂ","NEW PERSONAL BEST!" to "RECORD NOU!",
        "EASY" to "UȘOR","MEDIUM" to "MEDIU","HARD" to "GREU","DIFFICULTY" to "DIFICULTATE",
        "EASY • 3 SECOND CHANCES" to "UȘOR • 3 ȘANSE EXTRA","PRACTICE • NO ELIMINATION" to "ANTRENAMENT • FĂRĂ ELIMINARE",
        "EDIT" to "EDITARE","ENDLESS" to "INFINIT","ROYALE" to "ROYALE","PRACTICE" to "ANTRENAMENT",
        "ARENA SETUP ›" to "SETĂRI ARENĂ ›","?  HOW TO PLAY" to "?  CUM SE JOACĂ","PLAY" to "JOACĂ",
        "ARENA SETUP" to "SETĂRI ARENĂ","ARENA SIZE" to "MĂRIME ARENĂ","PARTICIPANTS" to "PARTICIPANȚI",
        "SMALL" to "MICĂ","CLASSIC" to "CLASICĂ","LARGE" to "MARE","DONE" to "GATA",
        "SKIN COLLECTION" to "COLECȚIE SKIN-URI","HOW TO PLAY" to "CUM SE JOACĂ",
        "Drag anywhere to steer your snake." to "Glisează pentru a schimba direcția.",
        "Hold BOOST to speed up (costs score)." to "Ține BOOST pentru viteză (costă puncte).",
        "Eat orbs to grow. Avoid bodies and borders." to "Adună bile. Evită șerpii și marginile.",
        "Magnet / Mega: pull nearby food." to "Magnet / Mega: atrag bilele.",
        "Shield: temporary collision protection." to "Scut: protecție temporară.",
        "Speed: faster movement. 2X: double food." to "Viteză: mai rapid. 2X: puncte duble.",
        "Royale: stay inside the shrinking zone." to "Royale: rămâi în zona sigură.",
        "Easy Endless: 3 rescues, slower pace." to "Ușor infinit: 3 salvări, ritm relaxat.",
        "Practice: no elimination, no records." to "Antrenament: fără eliminare sau recorduri.",
        "GOT IT" to "AM ÎNȚELES","ACHIEVEMENTS" to "REALIZĂRI","ACHIEVEMENTS ›" to "REALIZĂRI ›","BACK" to "ÎNAPOI",
        "LITTLE EXPLORER" to "MIC EXPLORATOR","GROWING FAST" to "CREȘTERE RAPIDĂ","GIANT SNAKE" to "ȘARPE URIAȘ",
        "SURVIVOR" to "SUPRAVIEȚUITOR","TOP OF THE ARENA" to "LIDERUL ARENEI","ROYAL CHAMPION" to "CAMPION ROYALE",
        "Survive 30 seconds" to "Rezistă 30 de secunde","Reach 250 score" to "Adună 250 de puncte","Reach 500 score" to "Adună 500 de puncte",
        "Survive 120 seconds" to "Rezistă 120 de secunde","Reach rank 1" to "Ajungi pe locul 1","Win a Battle Royale" to "Câștigă un Royale",
        "CAREER STATS" to "STATISTICI","Completed games" to "Meciuri finalizate","Best score" to "Record",
        "Total kills" to "Total eliminări","Best kills" to "Record eliminări","Royale wins" to "Victorii Royale",
        "Longest run (s)" to "Durată record (s)","Level" to "Nivel","Top 3 runs" to "Meciuri top 3","CLOSE" to "ÎNCHIDE",
        "LEADERBOARD" to "CLASAMENT","DRAG TO STEER" to "GLISEAZĂ PENTRU DIRECȚIE","NO ELIMINATION" to "FĂRĂ ELIMINARE",
        "TURN AWAY FROM THE EDGE" to "ÎNTOARCE DE LA MARGINE","ZONE SHRINKING" to "ZONA SE MICȘOREAZĂ",
        "PAUSED" to "PAUZĂ","VICTORY!" to "VICTORIE!","VICTORY" to "VICTORIE","WELL PLAYED!" to "BRAVO!",
        "GAME OVER" to "FINAL DE JOC","RESUME" to "CONTINUĂ","PLAY AGAIN" to "JOACĂ DIN NOU","MAIN MENU" to "MENIU PRINCIPAL",
        "NICE MOVE!" to "SUPER MIȘCARE!","SECOND CHANCE!" to "ÎNCĂ O ȘANSĂ!","KEEP GOING!" to "CONTINUĂ!",
        "MAGNET!" to "MAGNET!","MEGA!" to "MEGA MAGNET!","SHIELD!" to "SCUT!","SPEED!" to "VITEZĂ!","DOUBLE!" to "PUNCTE DUBLE!",
        "Rainbow" to "Curcubeu","Unicorn" to "Unicorn","Glitter" to "Sclipici","Candy Land" to "Țara Dulciurilor",
        "Underwater" to "Sub apă","Space" to "Spațiu","Magic Forest" to "Pădure Magică",
        "EXTRAS" to "EXTRA","EXTRAS ›" to "EXTRA ›","DESIGN YOUR SNAKE ›" to "CREEAZĂ ȘARPELE ›","CUSTOM SNAKE" to "ȘARPE PERSONALIZAT",
        "BODY COLOR" to "CULOARE CORP","ACCENT COLOR" to "CULOARE MODEL","USE SKIN" to "FOLOSEȘTE SKIN","ASSIST ACTIVE" to "AJUTOR ACTIV","Custom" to "Personalizat"
    )
    private val parts=listOf(
        " SNAKES • OFFLINE BATTLE" to " ȘERPI • OFFLINE","SKIN: " to "SKIN: "," • STATS ›" to " • STATISTICI ›",
        "SOUND ON" to "SUNET DA","SOUND OFF" to "SUNET NU","HAPTICS ON" to "VIBRAȚII DA","HAPTICS OFF" to "VIBRAȚII NU",
        "EFFECTS: HIGH" to "EFECTE: MAXIM","EFFECTS: LOW" to "EFECTE: MINIM","FPS COUNTER: ON" to "CONTOR FPS: DA","FPS COUNTER: OFF" to "CONTOR FPS: NU",
        "THEME: " to "TEMĂ: ","LANGUAGE: " to "LIMBĂ: ","LEVEL " to "NIVEL "," UNLOCKED" to " DEBLOCATE",
        "EASY • " to "UȘOR • ","MEDIUM • " to "MEDIU • ","HARD • " to "GREU • "," • ENDLESS" to " • INFINIT",
        " KILLS" to " ELIM.","YOU " to "TU ","CHANCES " to "ȘANSE "," ALIVE" to " ÎN JOC",
        "ZONE CLOSES IN " to "ZONA SCADE ÎN ","SCORE " to "SCOR ","KILLS " to "ELIM. ","Survived " to "Ai rezistat ",
        " • Every run counts" to " • Bravo!","BEST " to "RECORD ","Eliminated by " to "Eliminat de ",
        "Outside the safe zone" to "În afara zonei","Hit the arena border" to "Ai atins marginea","Candy Land" to "Țara Dulciurilor",
        "ADAPTIVE EASY: ON" to "AJUTOR ADAPTIV: DA","ADAPTIVE EASY: OFF" to "AJUTOR ADAPTIV: NU","SMART CAMERA: ON" to "CAMERĂ DINAMICĂ: DA","SMART CAMERA: OFF" to "CAMERĂ DINAMICĂ: NU",
        "SPECIAL ARENA: ON" to "ARENĂ SPECIALĂ: DA","SPECIAL ARENA: OFF" to "ARENĂ SPECIALĂ: NU","LOCAL PROFILE: " to "PROFIL LOCAL: ","EYES: " to "OCHI: ","ACCESSORY: " to "ACCESORIU: ",
        "Underwater" to "Sub apă","Space" to "Spațiu","Magic Forest" to "Pădure Magică","Rainbow" to "Curcubeu","Glitter" to "Sclipici"
    )
    fun label(value:String):String {
        exact[value]?.let{return it}
        var out=value
        for((from,to) in parts) if(out.contains(from))out=out.replace(from,to)
        return out
    }
}
