package com.capibaram.panel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.util.Base64
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.database.FirebaseDatabase
import java.io.ByteArrayOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var previewCard: LinearLayout
    private lateinit var previewTitle: TextView
    private lateinit var previewBadge: TextView
    private lateinit var previewImg: ImageView
    private lateinit var previewMsg: TextView

    private lateinit var pinInput: EditText
    private lateinit var titleInput: EditText
    private lateinit var animSpinner: Spinner
    private lateinit var msgInput: EditText
    private lateinit var statusText: TextView

    private var compressedBase64 = ""
    private var selectedBg = "#1e222d"
    private var selectedFg = "#ffffff"
    private var selectedAnim = "none"
    private var selectedFont = "default"

    private val animValues = listOf("none", "hearts", "capybara", "sparkles", "envelope")
    private val animEmojis = listOf("❌", "💖", "🦫", "✨", "💌")

    private val fonts = listOf(
        "default" to "Modern",
        "cursive" to "El Yazısı",
        "serif" to "Klasik",
        "mono" to "Daktilo"
    )
    private val fontButtons = mutableListOf<TextView>()

    private val themes = listOf(
        "#1e222d" to "#ffffff",
        "#3b1d2a" to "#ffe4e6",
        "#2d231a" to "#fef3c7",
        "#142b24" to "#d1fae5",
        "#261b36" to "#ede9fe",
        "#16263b" to "#e0f2fe",
        "#09090b" to "#fafafa",
        "#fce7f3" to "#831843",
        "#fef3c7" to "#78350f",
        "#f8fafc" to "#0f172a"
    )
    private val themeButtons = mutableListOf<View>()

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            processSelectedImage(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initFirebase()

        val prefs = getSharedPreferences("panel_prefs", Context.MODE_PRIVATE)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0F1115"))
            isFillViewport = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(44, 64, 44, 64)
        }

        val header = TextView(this).apply {
            text = "🦫 Capibaram Paneli"
            textSize = 22f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 32)
        }
        root.addView(header)

        // Canlı Widget Önizleme Kartı
        previewCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 36, 40, 36)
            minimumHeight = 360
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 36
            }
        }

        val topRow = RelativeLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        previewTitle = TextView(this).apply {
            text = "SANA NOT"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            isAllCaps = true
            gravity = Gravity.CENTER
            setPadding(140, 0, 140, 0)
            layoutParams = RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                addRule(RelativeLayout.CENTER_IN_PARENT)
            }
        }
        topRow.addView(previewTitle)

        previewBadge = TextView(this).apply {
            text = "✨ Dokun"
            textSize = 10f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(20, 6, 20, 6)
            visibility = View.GONE
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#44000000"))
                cornerRadius = 24f
            }
            layoutParams = RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                addRule(RelativeLayout.ALIGN_PARENT_END)
                addRule(RelativeLayout.CENTER_VERTICAL)
            }
        }
        topRow.addView(previewBadge)
        previewCard.addView(topRow)

        previewImg = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                420
            ).apply {
                topMargin = 24
                bottomMargin = 16
            }
        }
        previewCard.addView(previewImg)

        previewMsg = TextView(this).apply {
            text = "Buraya yazdığın not anında ana ekrana düşecek..."
            textSize = 21f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 28
                bottomMargin = 16
            }
        }
        previewCard.addView(previewMsg)
        root.addView(previewCard)

        // Kontrol Form Kartı
        val formCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#181B22"))
                setStroke(2, Color.parseColor("#2A2F3D"))
                cornerRadius = 40f
            }
        }

        formCard.addView(makeLabel("Güvenlik PIN'i"))
        pinInput = makeInput("Örn: 2709").apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setText(prefs.getString("saved_pin", ""))
        }
        formCard.addView(pinInput)

        val rowTitleAnim = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 24 }
        }

        val colTitle = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f).apply {
                rightMargin = 20
            }
        }
        colTitle.addView(makeLabel("Üst Başlık"))
        titleInput = makeInput("SANA NOT").apply {
            setText("SANA NOT")
            filters = arrayOf(InputFilter.LengthFilter(25))
        }
        colTitle.addView(titleInput)
        rowTitleAnim.addView(colTitle)

        val colAnim = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        colAnim.addView(makeLabel("Animasyon"))
        animSpinner = Spinner(this).apply {
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#101318"))
                setStroke(2, Color.parseColor("#2A2F3D"))
                cornerRadius = 24f
            }
            minimumHeight = 115
            adapter = object : ArrayAdapter<String>(this@MainActivity, android.R.layout.simple_spinner_item, animEmojis) {
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                    return (super.getView(position, convertView, parent) as TextView).apply {
                        gravity = Gravity.CENTER
                        textSize = 20f
                        setTextColor(Color.WHITE)
                    }
                }
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    return (super.getDropDownView(position, convertView, parent) as TextView).apply {
                        gravity = Gravity.CENTER
                        textSize = 22f
                        setPadding(20, 24, 20, 24)
                        setBackgroundColor(Color.parseColor("#181B22"))
                        setTextColor(Color.WHITE)
                    }
                }
            }
        }
        colAnim.addView(animSpinner)
        rowTitleAnim.addView(colAnim)
        formCard.addView(rowTitleAnim)

        formCard.addView(makeLabel("Yazı Tipi (Font)", topMargin = 24))
        val fontRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        fonts.forEachIndexed { idx, pair ->
            val fBtn = TextView(this).apply {
                text = pair.second
                textSize = 13f
                typeface = getTypeface(pair.first)
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(12, 22, 12, 22)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx < fonts.lastIndex) rightMargin = 14
                }
                setOnClickListener {
                    selectedFont = pair.first
                    refreshFontSelection(idx)
                    updatePreviewStyle()
                }
            }
            fontButtons.add(fBtn)
            fontRow.addView(fBtn)
        }
        formCard.addView(fontRow)

        formCard.addView(makeLabel("Mesajın", topMargin = 24))
        msgInput = makeInput("Mesajını yaz...").apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            minLines = 3
            gravity = Gravity.TOP or Gravity.START
        }
        formCard.addView(msgInput)

        formCard.addView(makeLabel("Fotoğraf", topMargin = 24))
        val photoRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val pickPhotoBtn = Button(this).apply {
            text = "🖼️ Galeriden Seç"
            setTextColor(Color.WHITE)
            isAllCaps = false
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#252A36"))
                cornerRadius = 24f
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f).apply {
                rightMargin = 16
            }
            setOnClickListener { pickImageLauncher.launch("image/*") }
        }
        val clearPhotoBtn = Button(this).apply {
            text = "Kaldır"
            setTextColor(Color.parseColor("#F87171"))
            isAllCaps = false
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#252A36"))
                cornerRadius = 24f
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                compressedBase64 = ""
                previewImg.visibility = View.GONE
                updatePreviewStyle()
            }
        }
        photoRow.addView(pickPhotoBtn)
        photoRow.addView(clearPhotoBtn)
        formCard.addView(photoRow)

        formCard.addView(makeLabel("Widget Rengi", topMargin = 24))
        val paletteRow1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val paletteRow2 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 18 }
        }

        themes.forEachIndexed { index, pair ->
            val swatch = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(86, 86).apply {
                    rightMargin = 22
                }
                setOnClickListener {
                    selectedBg = pair.first
                    selectedFg = pair.second
                    refreshThemeSelection(index)
                    updatePreviewStyle()
                }
            }
            themeButtons.add(swatch)
            if (index < 5) paletteRow1.addView(swatch) else paletteRow2.addView(swatch)
        }
        formCard.addView(paletteRow1)
        formCard.addView(paletteRow2)

        val sendBtn = Button(this).apply {
            text = "Widget'ı Güncelle 🚀"
            setTextColor(Color.BLACK)
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            isAllCaps = false
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F59E0B"))
                cornerRadius = 28f
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 36 }
            setOnClickListener { sendToFirebase() }
        }
        formCard.addView(sendBtn)

        statusText = TextView(this).apply {
            text = ""
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }
        formCard.addView(statusText)

        root.addView(formCard)
        scroll.addView(root)
        setContentView(scroll)

        setupListeners()
        refreshFontSelection(0)
        refreshThemeSelection(0)
        updatePreviewStyle()
    }

    private fun getTypeface(fontKey: String): Typeface {
        return when (fontKey) {
            "cursive" -> Typeface.create("cursive", Typeface.BOLD)
            "serif" -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
            "mono" -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            else -> Typeface.DEFAULT_BOLD
        }
    }

    private fun initFirebase() {
        if (FirebaseApp.getApps(this).isEmpty()) {
            val options = FirebaseOptions.Builder()
                .setApiKey("AIzaSyC0v5GzJLZ1E0FsmU4TJfztBnxjCsVgxe0")
                .setApplicationId("1:1015974172861:web:d30546189b1003bcbfbfd4")
                .setDatabaseUrl("https://capibara-e1188-default-rtdb.europe-west1.firebasedatabase.app")
                .setProjectId("capibara-e1188")
                .build()
            FirebaseApp.initializeApp(this, options)
        }
    }

    private fun setupListeners() {
        titleInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                previewTitle.text = s?.toString()?.ifBlank { " " } ?: " "
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        msgInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                previewMsg.text = s?.toString()?.ifBlank { " " } ?: " "
                updatePreviewStyle()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        animSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedAnim = animValues[position]
                previewBadge.visibility = if (selectedAnim == "none") View.GONE else View.VISIBLE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun refreshFontSelection(activeIndex: Int) {
        fontButtons.forEachIndexed { i, btn ->
            btn.background = GradientDrawable().apply {
                cornerRadius = 22f
                if (i == activeIndex) {
                    setColor(Color.parseColor("#252A36"))
                    setStroke(4, Color.parseColor("#F59E0B"))
                } else {
                    setColor(Color.parseColor("#101318"))
                    setStroke(2, Color.parseColor("#2A2F3D"))
                }
            }
        }
    }

    private fun refreshThemeSelection(activeIndex: Int) {
        themeButtons.forEachIndexed { i, btn ->
            val bgHex = themes[i].first
            btn.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(bgHex))
                if (i == activeIndex) {
                    setStroke(6, Color.parseColor("#F59E0B"))
                } else {
                    setStroke(3, Color.parseColor("#44FFFFFF"))
                }
            }
        }
    }

    private fun updatePreviewStyle() {
        val bgInt = Color.parseColor(selectedBg)
        val fgInt = Color.parseColor(selectedFg)
        previewCard.background = GradientDrawable().apply {
            setColor(bgInt)
            cornerRadius = 52f
        }
        previewTitle.setTextColor(fgInt)
        previewMsg.setTextColor(fgInt)
        previewTitle.typeface = getTypeface(selectedFont)
        previewMsg.typeface = getTypeface(selectedFont)

        val len = msgInput.text.toString().trim().length
        val hasImg = previewImg.visibility == View.VISIBLE
        val sizeSp = if (hasImg) {
            if (len <= 30) 17f else 14f
        } else {
            when {
                len <= 20 -> 24f
                len <= 55 -> 19f
                else -> 16f
            }
        }
        previewMsg.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
    }

    private fun processSelectedImage(uri: Uri) {
        try {
            val bitmap: Bitmap? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    val w = info.size.width
                    val h = info.size.height
                    val maxDim = maxOf(w, h)
                    if (maxDim > 500) {
                        val ratio = 500f / maxDim
                        decoder.setTargetSize((w * ratio).toInt(), (h * ratio).toInt())
                    }
                }
            } else {
                contentResolver.openInputStream(uri)?.use { stream ->
                    val raw = BitmapFactory.decodeStream(stream) ?: return
                    val maxDim = maxOf(raw.width, raw.height)
                    if (maxDim > 500) {
                        val ratio = 500f / maxDim
                        Bitmap.createScaledBitmap(raw, (raw.width * ratio).toInt(), (raw.height * ratio).toInt(), true)
                    } else {
                        raw
                    }
                }
            }

            if (bitmap != null) {
                val out = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 75, out)
                val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                compressedBase64 = "data:image/jpeg;base64,$b64"
                previewImg.setImageBitmap(bitmap)
                previewImg.visibility = View.VISIBLE
                updatePreviewStyle()
            }
        } catch (e: Exception) {
            statusText.setTextColor(Color.parseColor("#F87171"))
            statusText.text = "Fotoğraf işlenemedi: ${e.message}"
        }
    }

    private fun sendToFirebase() {
        val pin = pinInput.text.toString().trim()
        if (pin.isEmpty()) {
            statusText.setTextColor(Color.parseColor("#F87171"))
            statusText.text = "Önce PIN gir bro."
            return
        }

        getSharedPreferences("panel_prefs", Context.MODE_PRIVATE).edit()
            .putString("saved_pin", pin)
            .apply()

        statusText.setTextColor(Color.parseColor("#FBBF24"))
        statusText.text = "Gönderiliyor..."

        val payload = mapOf(
            "pin" to pin,
            "title" to titleInput.text.toString().trim(),
            "message" to msgInput.text.toString().trim(),
            "imageBase64" to compressedBase64,
            "animation" to selectedAnim,
            "bgColor" to selectedBg,
            "fgColor" to selectedFg,
            "font" to selectedFont,
            "updatedAt" to System.currentTimeMillis()
        )

        FirebaseDatabase.getInstance().getReference("live_widget")
            .setValue(payload)
            .addOnSuccessListener {
                statusText.setTextColor(Color.parseColor("#4ADE80"))
                statusText.text = "✅ Gönderildi! Widget güncellendi."
            }
            .addOnFailureListener { err ->
                statusText.setTextColor(Color.parseColor("#F87171"))
                statusText.text = "Hata: ${err.message}"
            }
    }

    private fun makeLabel(textStr: String, topMargin: Int = 0): TextView {
        return TextView(this).apply {
            text = textStr
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                this.topMargin = topMargin
                bottomMargin = 10
            }
        }
    }

    private fun makeInput(hintStr: String): EditText {
        return EditText(this).apply {
            hint = hintStr
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 15f
            setPadding(28, 24, 28, 24)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#101318"))
                setStroke(2, Color.parseColor("#2A2F3D"))
                cornerRadius = 24f
            }
        }
    }
}