(() => {
    const movingClass = "background-moving";

    document.addEventListener("click", () => {
        document.body.classList.remove(movingClass);
        void document.body.offsetWidth;
        document.body.classList.add(movingClass);
    });

    document.body.addEventListener("animationend", (event) => {
        if (event.animationName === "background-click") {
            document.body.classList.remove(movingClass);
        }
    });
})();
