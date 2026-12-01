package com.example.chefsito.utils

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.chefsito.data.domain.RecipeCostBreakdown
import com.example.chefsito.data.domain.RecipeCosting
import com.example.chefsito.data.local.entity.RecipeEntity
import java.io.File
import java.io.FileOutputStream

object PdfExporter {


    fun exportRecipe(
        context: Context,
        recipe: RecipeEntity,
        breakdown: RecipeCostBreakdown
    ): File? {
                ?: File(context.filesDir, "documents")

        val safeTitle = recipe.title
            .replace(Regex("[^A-Za-z0-9ÁÉÍÓÚáéíóúÑñ _-]"), "")
            .trim()
            .replace(Regex("\\s+"), "_")
            .take(48)
            .ifBlank { "receta" }
        val file = File(documentsDir, "${safeTitle}_${System.currentTimeMillis()}.pdf")

        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(pageInfo(pageNumber))
        var canvas = page.canvas

        }
        }

            document.finishPage(page)
            page = document.startPage(pageInfo(pageNumber))
            canvas = page.canvas
        }

        }


        }

            var line = ""
            words.forEach { word ->
                val candidate = if (line.isEmpty()) word else "$line $word"
                    line = word
                } else {
                    line = candidate
                }
            }
            if (line.isNotEmpty()) {
        }
        }

            document.finishPage(page)
            document.close()
            file

            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            }
        }
    }
        }
}
