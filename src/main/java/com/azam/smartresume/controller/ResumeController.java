package com.azam.smartresume.controller;

import com.azam.smartresume.model.Resume;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.itextpdf.text.Element;


import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Controller
public class ResumeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("resume", new Resume());
        model.addAttribute("atsScore", null); // Initially no score
        model.addAttribute("atsFeedback", "");
        return "form";
    }

    @PostMapping("/generate")
    public String generatePdfAndAts(@ModelAttribute Resume resume, Model model, HttpServletResponse response)
            throws IOException, DocumentException {

        // ===== Generate PDF =====
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=" + resume.getName() + "_resume.pdf");

        Document document = new Document(PageSize.A4, 40, 40, 25, 25);
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, new BaseColor(0, 51, 153));
        Font textFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
        Font linkFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, new BaseColor(0, 102, 204));

        // ===== HEADER =====
        Paragraph name = new Paragraph(resume.getName(), nameFont);
        name.setAlignment(Element.ALIGN_CENTER);
        document.add(name);

        Phrase contact = new Phrase();
        contact.add(new Chunk(resume.getEmail() + " | " + resume.getPhone() + " | ", textFont));

        Chunk linkedin = new Chunk("LinkedIn", linkFont);
        linkedin.setAnchor(resume.getLinkedin());
        contact.add(linkedin);
        contact.add(new Chunk(" | ", textFont));

        Chunk github = new Chunk("GitHub", linkFont);
        github.setAnchor(resume.getGithub());
        contact.add(github);

        Paragraph contactLine = new Paragraph(contact);
        contactLine.setAlignment(Element.ALIGN_CENTER);
        document.add(contactLine);
        document.add(Chunk.NEWLINE);

        // ===== SUMMARY =====
        document.add(new Paragraph("Profile Summary", sectionFont));
        document.add(new Paragraph(resume.getSummary().replaceAll("\\s+", " "), textFont));
        document.add(Chunk.NEWLINE);

        // ===== TECHNICAL SKILLS =====
        document.add(new Paragraph("Technical Skills", sectionFont));
        Paragraph skills = new Paragraph();
        skills.add(new Phrase("Programming Languages: ", linkFont));
        skills.add(new Phrase(resume.getProgrammingLanguages() + "\n", textFont));
        skills.add(new Phrase("Frameworks: ", linkFont));
        skills.add(new Phrase(resume.getFrameworks() + "\n", textFont));
        skills.add(new Phrase("Databases: ", linkFont));
        skills.add(new Phrase(resume.getDatabases() + "\n", textFont));
        skills.add(new Phrase("Tools: ", linkFont));
        skills.add(new Phrase(resume.getTools() + "\n", textFont));
        skills.add(new Phrase("Cloud & DevOps Tools: ", linkFont));
        skills.add(new Phrase(resume.getCloudDevopsTools() + "\n", textFont));
        skills.add(new Phrase("Version Control: ", linkFont));
        skills.add(new Phrase(resume.getVersionControl() + "\n", textFont));
        document.add(skills);
        document.add(Chunk.NEWLINE);

        // ===== EDUCATION =====
        document.add(new Paragraph("Education", sectionFont));
        document.add(new Paragraph(resume.getEducation(), textFont));
        document.add(Chunk.NEWLINE);

        // ===== PROJECTS =====
        document.add(new Paragraph("Projects", sectionFont));
        document.add(createProjectParagraph(resume.getProject1(), resume.getProject1Details(), resume.getProject1Link()));
        document.add(createProjectParagraph(resume.getProject2(), resume.getProject2Details(), resume.getProject2Link()));
        document.add(createProjectParagraph(resume.getProject3(), resume.getProject3Details(), resume.getProject3Link()));

        // ===== EXPERIENCE =====
        if (resume.getExperience() != null && !resume.getExperience().isBlank()) {
            document.add(new Paragraph("Experience", sectionFont));
            document.add(new Paragraph(resume.getExperience(), textFont));
        }

        // ===== ACHIEVEMENTS =====
        document.add(new Paragraph("Achievements", sectionFont));
        document.add(new Paragraph(resume.getAchievements(), textFont));

        // ===== SOFT SKILLS =====
        document.add(Chunk.NEWLINE);
        document.add(new Paragraph("Soft Skills", sectionFont));
        document.add(new Paragraph(resume.getSoftskills(), textFont));

        document.close();

        // ===== Calculate ATS Score =====
        int score = calculateAtsScore(resume);
        String feedback = getAtsFeedback(score);

        // Show score on same page
        model.addAttribute("resume", new Resume());
        model.addAttribute("atsScore", score);
        model.addAttribute("atsFeedback", feedback);

        return "form"; // reloads form.html with ATS results
    }

    // === Helper for clickable project titles ===
    private Paragraph createProjectParagraph(String title, String details, String link) {
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new BaseColor(0, 102, 204));
        Font textFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

        Chunk clickableTitle = new Chunk(title, titleFont);
        clickableTitle.setAnchor(link);

        Paragraph p = new Paragraph();
        p.add(clickableTitle);
        p.add(new Chunk("\n" + details.replaceAll("\\s+", " "), textFont));
        p.setSpacingAfter(6);
        return p;
    }

    // === ATS Scoring Logic ===
    private int calculateAtsScore(Resume resume) {
        String combinedText = (
                resume.getSummary() + " " +
                resume.getProgrammingLanguages() + " " +
                resume.getFrameworks() + " " +
                resume.getDatabases() + " " +
                resume.getTools() + " " +
                resume.getCloudDevopsTools() + " " +
                resume.getVersionControl() + " " +
                resume.getProject1Details() + " " +
                resume.getProject2Details() + " " +
                resume.getProject3Details()
        ).toLowerCase();

        // ✅ Use java.util.List to avoid ambiguity
        java.util.List<String> keywords = Arrays.asList(
                "java", "spring boot", "hibernate", "rest api", "mysql",
                "aws", "docker", "git", "maven", "microservices",
                "postman", "react", "kubernetes", "junit", "api", "jenkins"
        );

        int matched = 0;
        for (String keyword : keywords) {
            if (combinedText.contains(keyword)) matched++;
        }

        return (int) ((matched / (double) keywords.size()) * 100);
    }

    private String getAtsFeedback(int score) {
        if (score >= 85) return "✅ Excellent – Your resume is highly ATS-friendly!";
        else if (score >= 70) return "👍 Good – Add more relevant keywords.";
        else if (score >= 50) return "⚙️ Fair – Improve technical keyword density.";
        else return "❌ Poor – Missing important job-related terms.";
    }
}
