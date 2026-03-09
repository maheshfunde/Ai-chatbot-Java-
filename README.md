<!-- README.md -->

<div align="center">

# 🤖 JavaBot - AI Chatbot

### A full-stack AI chatbot built with Spring Boot, LangChain4j & Ollama

[![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-green?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![LangChain4j](https://img.shields.io/badge/LangChain4j-0.31.0-blue?style=for-the-badge)](https://docs.langchain4j.dev/)
[![Ollama](https://img.shields.io/badge/Ollama-Local%20LLM-black?style=for-the-badge)](https://ollama.com/)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=for-the-badge&logo=docker)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)](LICENSE)

<br/>

**A production-style AI chatbot that runs 100% locally and FREE using open-source LLMs.**

[Live Demo](#demo) • [Features](#-features) • [Quick Start](#-quick-start) • [Architecture](#-architecture) • [API Docs](#-api-documentation) • [Contributing](#-contributing)

<br/>
</div>

---

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Quick Start](#-quick-start)
    - [Prerequisites](#prerequisites)
    - [Option 1: Run Locally](#option-1-run-locally-recommended)
    - [Option 2: Run with Docker](#option-2-run-with-docker)
- [Project Structure](#-project-structure)
- [API Documentation](#-api-documentation)
- [Configuration](#-configuration)
- [Testing](#-testing)
- [Screenshots](#-screenshots)
- [Roadmap](#-roadmap)
- [What I Learned](#-what-i-learned)
- [Contributing](#-contributing)
- [License](#-license)
- [Acknowledgements](#-acknowledgements)

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| 🤖 **AI-Powered Chat** | Natural language conversations using local LLMs via Ollama |
| 💬 **Multi-Turn Conversations** | Session-based memory maintains context across messages |
| 🎨 **Modern UI** | Beautiful, responsive chat interface with dark theme |
| 📝 **Markdown Support** | AI responses rendered with full markdown formatting |
| 💻 **Code Highlighting** | Syntax highlighting for code blocks in responses |
| 🔌 **REST API** | Full REST API for integration with other applications |
| 🆓 **100% Free** | Runs entirely on your local machine — no API keys needed |
| 🔒 **Privacy First** | No data sent to external servers — everything stays local |
| 🐳 **Docker Ready** | One-command deployment with Docker Compose |
| ✅ **Tested** | Unit tests with Mockito for reliable code |
| ⚡ **Quick Actions** | Pre-built prompt buttons for common questions |
| 📱 **Responsive** | Works on desktop, tablet, and mobile |

---

## 🛠 Tech Stack

### Backend
| Technology             | Purpose |
|------------------------|---------|
| **Java 21**            | Primary programming language |
| **Spring Boot 3.2.5**  | Web framework & dependency injection |
| **LangChain4j 0.31.0** | AI/LLM integration library |
| **Ollama**             | Local LLM inference engine |
| **Maven**              | Build tool & dependency management |
| **JUnit 5 + Mockito**  | Testing framework |

### Frontend
| Technology | Purpose |
|-----------|---------|
| **Thymeleaf** | Server-side template engine |
| **Vanilla JavaScript** | Client-side logic (ES6+ async/await) |
| **CSS3** | Modern styling with CSS variables & animations |
| **marked.js** | Markdown to HTML rendering |
| **highlight.js** | Code syntax highlighting |

### DevOps
| Technology | Purpose |
|-----------|---------|
| **Docker** | Containerization (multi-stage build) |
| **Docker Compose** | Multi-container orchestration |

---