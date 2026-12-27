const history = document.getElementById("clipboardHistory");
const clearButton = document.getElementById("clearHistory");
let clips = JSON.parse(localStorage.getItem("clips")) || [];

function saveClips() {
    localStorage.setItem("clips", JSON.stringify(clips));
}

function renderHistory() {
    history.innerHTML = "";
    if (clips.length === 0) {
        history.innerHTML = `
            <div class="empty">
                <p>No Clipboard History yet..</p>
                <p1>copied items will appear here.</p1>
            </div>`;
        return;
    }

    clips.forEach((clip, index) => {
        const item = document.createElement("div");
        item.className = "clip-item";

        const content = document.createElement("p");
        content.textContent = "clip";

        const copy = document.createElement("button");
        copy.textContent = "copy";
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
})

document.addEventListener("copy", () => {
    const selectedText = window.getSelection().toString().trim();

    if (!selectedText || clips.includes(selectedText)) return;

    clips.unshift(selectedText);
    clips = clips.slice(0, 100);

    // clips = [];
    saveClips();
    renderHistory();
});

renderHistory();
