package com.ultron.ai.vision.ai

/**
 * Visual intelligence modes supported by ULTRON Vision AI.
 */
enum class VisionMode(val displayName: String, val tag: String) {
    OBJECT("Object", "OBJECT"),
    OCR_TEXT("OCR Text", "OCR TEXT"),
    TRANSLATE("Translate", "TRANSLATE"),
    MATH_SOLVER("Math", "MATH SOLVER"),
    CODE_DEBUG("Code", "CODE / DEBUG"),
    SCENE_ASSIST("Scene", "SCENE ASSIST"),
    QR_BARCODE("QR Code", "QR / BARCODE"),
    DOCUMENT("Document", "DOCUMENT")
}
