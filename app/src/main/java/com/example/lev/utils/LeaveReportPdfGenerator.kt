package com.example.lev.utils

import android.content.Context
import com.example.lev.data.LeaveWithEmployee
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object LeaveReportPdfGenerator {

    fun generatePdf(
        context: Context,
        leaves: List<LeaveWithEmployee>,
        approved: Int,
        rejected: Int
    ): File {

        val fileName = "Leave_Report_${System.currentTimeMillis()}.pdf"
        val file = File(context.getExternalFilesDir(null), fileName)

        val writer = PdfWriter(file)
        val pdfDoc = PdfDocument(writer)
        val document = Document(pdfDoc)

        // ---------------- TITLE ----------------
        document.add(
            Paragraph("HR Leave Management System - Summary Report")
                .setBold()
                .setFontSize(22f)
        )
        
        val dateSdf = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())
        document.add(Paragraph("Generated on: ${dateSdf.format(Date())}"))

        document.add(Paragraph(" "))

        // ---------------- SUMMARY ----------------
        document.add(Paragraph("Executive Summary").setBold().setFontSize(16f))
        document.add(Paragraph("Total Requests Processed: ${leaves.size}"))
        document.add(Paragraph("Approved Applications: $approved"))
        document.add(Paragraph("Rejected Applications: $rejected"))

        document.add(Paragraph(" "))
        document.add(Paragraph("Detailed Breakdown").setBold().setFontSize(16f))
        document.add(Paragraph(" "))

        // ---------------- DATA ----------------
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        leaves.forEach { leave ->

            document.add(
                Paragraph(
                    """
                    Employee: ${leave.employeeName} (${leave.employeeDepartment})
                    Leave Type: ${leave.leaveType}
                    Duration: ${leave.totalDays} days (${sdf.format(Date(leave.startDate))} - ${sdf.format(Date(leave.endDate))})
                    Status: ${leave.status}
                    Reason: ${leave.reason}
                    -------------------------------------------------------------------------------
                    """.trimIndent()
                )
            )
        }

        document.close()

        return file
    }
}
