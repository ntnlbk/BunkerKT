# Bunker
## Project Description
TODO

## User Guide
This is a short, beginner-friendly guide on how to run and play Bunker on your own device. To start playing, you need an absolute minimum of programming or IT skills — just read carefully and follow these step-by-step instructions.

### Requirements

#### Minimum system requirements
- Windows, macOS, or Linux
- **Docker** (Docker Engine + Docker Compose, or Docker Desktop)
    
  For Windows or macOS: download and install Docker Desktop from the official [website](https://www.docker.com/products/docker-desktop/).
    
  Check if Docker is ready with these commands:
  ```bash
  docker --version
  docker compose version
  ```
- **Git** installed to download the project locally.
- **Cloudflare Tunnel (`cloudflared`)** installed (optional — only needed if you want to play online with friends).
- For AI-generated endgame: a lot of RAM.
- For AI-generated arts: macOS.

#### System requirements for AI-generated endgame
The minimum system requirements mentioned above are enough to run Bunker locally, but to unlock AI generation for the endgame, you should also install and configure **Ollama**.

- Download Ollama from the official [website](https://ollama.com/download).
- Run Ollama.
- Choose and pull a model, then verify that Ollama is running:
  ```bash
  ollama pull gemma4:31b
  ollama list
  ```
  Please note that while **gemma4:31b** is the model I recommend for the best AI experience, it is large and requires a minimum of 36 GB RAM to run smoothly. If you do not have enough RAM but still want to try AI generation, choose a lighter model (like `gemma4:12b` or `llama3.1:8b`, which should work fine with 16 GB of RAM), but be prepared for occasional hallucinations, as the endgame generation process requires a lot of context and tokens.
- Check if Ollama is running on port `11434`:
  ```bash
  curl -sS http://localhost:11434
  ```

#### System requirements for AI-generated arts (macOS only)
This feature is available only on macOS because it uses an app called **Draw Things**. If you are on another OS, you cannot use this feature for now.

For macOS users:
- Install the **Draw Things** application from the [App Store](https://apps.apple.com/pl/app/draw-things-offline-ai-art/id6444050820).
- Choose and pull a model (I recommend `FLUX.2 [klein] 4B (8-bit S)`).
- Create a new project.
- Go to **Settings -> Advanced -> API Server**. Click **Enable** and choose the **HTTP** protocol. Check that the port is `7860` (default).
- Check if Draw Things is running on port `7860`:
  ```bash
  curl -sS http://localhost:7860
  ```
  You should see a JSON response with Draw Things settings.

### Pulling the Project from GitHub
Download the repository into a folder and enter it:
```bash
git clone https://github.com/ntnlbk/BunkerKT.git bunker
cd bunker
```

### Environment Configuration
To set up the project configuration:
- Create a `.env` file by copying the `.env.example` file:
  ```bash
  cp .env.example .env
  ```
- Open the `.env` file in any text editor and modify it:
  - `GAME_LANGUAGE`: `ru` for Russian, `en` for English.
  - `AI_ENDGAME_ENABLED`: `true` if you have configured Ollama for the AI-generated endgame, or `false` to disable this feature.
  - If you want to use Ollama for the AI-generated endgame, also set `OLLAMA_BASE_URL`, `OLLAMA_MODEL`, `OLLAMA_NUM_CTX`, and `OLLAMA_THINK` for your setup and model. Otherwise, ignore those options.
  - `AI_IMAGES_ENABLED`: `true` if you are on macOS and want to use Draw Things to generate arts, or `false` otherwise.
  - If you are on macOS and want to use Draw Things to generate arts, also set `DRAW_THINGS_BASE_URL` (use `[http://host.docker.internal:7860](http://host.docker.internal:7860)` when running the app in Docker). Otherwise, ignore this option.

### How to Start the Game
After you have created and configured the `.env` file, you can start the game by building and running the Docker Compose containers:
```bash
docker compose up --build
```
This command will build and run the Bunker app at `http://localhost:8080`. This link is only available from your local machine.

If you want to play with friends over the internet, create a public tunnel to port `8080` using Cloudflare Tunnel:
```bash
cloudflared tunnel --url http://localhost:8080
```
This will generate a public link that you can share with your friends.

### How to End the Game
To stop the containers without deleting your database:
```bash
docker compose down
```

If you want to stop all containers and completely delete all game data:
```bash
docker compose down -v
```

