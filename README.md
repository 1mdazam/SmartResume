# 🧠 SmartResume – AI-Powered Resume Builder (Spring Boot + Thymeleaf)

SmartResume is a **Java Spring Boot web application** that allows users to create, generate, and download a professional resume in **PDF format** instantly.  
It includes smart features like **clickable LinkedIn & GitHub links**, and a structured **Technical Skills** layout for a clean one-page resume output.

---

## 🚀 Features

✅ **Dynamic Resume Form** – Fill your details easily using a simple web form.  
✅ **Instant PDF Generation** – Download your resume as a professionally formatted PDF (via iTextPDF).  
✅ **Clickable Links** – LinkedIn, GitHub, and Project titles open directly when clicked in the PDF.  
✅ **Categorized Technical Skills** – Programming Languages, Frameworks, Databases, Tools, Cloud & DevOps, Version Control.  
✅ **Compact Single Page Layout** – Auto spacing to keep resume neat and concise.  

---

## 🧰 Tech Stack

| Layer | Technology |
|-------|-------------|
| Backend | Java 17, Spring Boot 3 |
| Frontend | Thymeleaf, HTML, CSS |
| PDF Generator | iTextPDF |
| Build Tool | Maven |
| IDE | IntelliJ IDEA / VS Code |

---

## 📁 Folder Structure

SmartResume/
├── pom.xml
├── src/
│ ├── main/
│ │ ├── java/
│ │ │ └── com/azam/smartresume/
│ │ │ ├── SmartResumeApplication.java
│ │ │ ├── controller/
│ │ │ │ └── ResumeController.java
│ │ │ └── model/
│ │ │ └── Resume.java
│ │ └── resources/
│ │ ├── templates/
│ │ │ └── form.html
│ │ └── application.properties
└── README.md


---

## ⚙️ How to Run Locally

### 1️⃣ Clone the Repository
```bash
git clone https://github.com/1mdazam/SmartResume.git
cd SmartResume
