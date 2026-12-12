# Tic-Tac-Toe AI Prediction System

CSCI 370 — Software Engineering  
Queens College, Fall 2026  
Professor Chia-Ling Tsai

## Team 1
- Taheem Bhuiyan
- Seeram Govindan
- Tasnim Shahrin

## Overview

A Java desktop application that uses a Random Forest classifier to predict Tic-Tac-Toe outcomes, recommend moves, play against AI, and review games.

## Project Structure

- `code/model/` — Classifier and game logic
- `code/controller/` — Controllers
- `code/view/` — Graphical user interface
- `tests/` — Unit tests
- `data/` — Dataset
- `models/` — Trained model

## Requirements

- Java JDK 25
- Apache Maven

## Compile and Run

    mvn clean compile
    java -cp target/classes view.Main

## Run Unit Tests

    mvn clean test
