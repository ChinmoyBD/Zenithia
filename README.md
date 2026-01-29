# Zenithia: The Peak of Recruitment Technology

Zenithia is an advanced resume sorting system designed for HR professionals. It streamlines the recruitment process by scoring and shortlisting resumes based on relevance to job requirements. With powerful automation and integration capabilities, Zenithia saves time and ensures optimal candidate matching.

## Key Features

### 1. Requirements Upload

- User-friendly interface for uploading job descriptions and requirements.
- Structured input support for key criteria like skills, experience, and education.

### 2. Resume Upload

- Batch upload thousands of resumes in PDF format.
- Automatic parsing to extract relevant data:
  - Name
  - Contact information
  - Skills
  - Work experience
  - Education

### 3. Resume Scoring

- Integration with OpenAI API to analyze and score resumes based on job requirements.
- Customizable scoring threshold percentage defined by HRs.

### 4. Shortlisting

- Automatically shortlist resumes meeting the threshold.
- Display shortlisted resumes with sortable and filterable columns (e.g., name, score, experience).

### 5. Database Management

- Store shortlisted resumes' metadata in a secure database.
- Maintain logs of uploaded resumes and their scores for audits.

### 6. Optional Feature (Future Scope): Automatic Email Notification

- Send automated emails to shortlisted candidates.
- Configurable email templates for personalization.

## Technology Stack

### Backend: Spring Boot

- Develop REST APIs for resume parsing, scoring, and shortlisting.
- Integrate OpenAI API for advanced scoring.

### Frontend

- Web interface for uploading requirements and resumes, and viewing shortlisted candidates.

### Database

- MySQL for storing resume metadata and logs.

### Resume Parsing

- Use OpenAI API or Apache PDFBox for text extraction from PDF resumes.

### Deployment

- Cloud deployment on platforms like AWS, Azure, or Google Cloud.

## User Workflow

1. HR logs in to the system.
2. Uploads job requirements.
3. Batch uploads resumes.
4. Sets a scoring threshold percentage.
5. Initiates the scoring process.
6. Views and exports the list of shortlisted resumes.
7. (Optional) Sends automated emails to shortlisted candidates.

## API Integration Details

- **OpenAI API for Resume Scoring**
  - **Input:** Parsed resume text and job requirements.
  - **Output:** Relevance score.

## Scalability Considerations

- Efficient handling of thousands of resumes.
- Asynchronous processing for parsing and scoring.

## Security Measures

- Encrypt resumes during transit and at rest.
- Role-based access control for HRs.
- Secure storage of API keys and sensitive data.

## Future Enhancements

- Improved scoring with machine learning algorithms.
- Support for multiple languages.
- Export shortlisted resumes and reports in formats like CSV and PDF.
- Integration with applicant tracking systems (ATS).
- Analytical dashboard for shortlisting trends.

## Getting Started

### Prerequisites

- Java 11 or higher
- MySQL database
- Access to OpenAI API
- Cloud platform account (optional for deployment)

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/ChinmoyBD/zenithia.git
   ```
2. Navigate to the project directory:
   ```bash
   cd zenithia
   ```
3. Set up the database:
   - Create a MySQL database and configure the connection in `application.properties`.
4. Build and run the backend:
   ```bash
   ./mvnw spring-boot:run
   ```
5. Start the frontend:
   - Navigate to the `frontend` directory and follow the setup instructions.

### Usage

1. Access the web interface at `http://localhost:8080`.
2. Log in and follow the user workflow described above.

## Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository.
2. Create a feature branch.
3. Commit your changes.
4. Push to your fork and submit a pull request.

## License

This project is licensed under the MIT License.

---

Zenithia: Elevating the recruitment process to the highest point.


