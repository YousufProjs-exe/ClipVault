
const history = document.getElementById("clipboardHistory");
const clearButton = document.getElementById("clear");

let clips = [];

try {
    clips = JSON.parse(localStorage.getItem("clips")) || [];
} catch {
    clips = [];
}

function saveClips() {
    localStorage.setItem("clips", JSON.stringify(clips));
}

function renderHistory() {
    history.innerHTML = "";

    if (clips.length === 0) {
        history.innerHTML = `
            <div class="empty">
                <p>No Clipboard History yet..</p>
                <p>Copied items will appear here.</p>
            </div>
        `;
        return;
    }

    clips.forEach((clip) => {
        const item = document.createElement("div");
        item.className = "clip-item";

        const content = document.createElement("p");
        content.textContent = clip;

        const copy = document.createElement("button");
        copy.textContent = "Copy";

        copy.addEventListener("click", async () => {
            await navigator.clipboard.writeText(clip);
        });

        item.append(content, copy);
        history.appendChild(item);
    });
}

clearButton.addEventListener("click", () => {
    clips = [];
    saveClips();
    renderHistory();
});

document.addEventListener("copy", () => {
    const selectedText = window.getSelection().toString();

    if (!selectedText.trim() || clips.includes(selectedText)) return;

    clips.unshift(selectedText);
    clips = clips.slice(0, 100);

    saveClips();
    renderHistory();
});

renderHistory();
