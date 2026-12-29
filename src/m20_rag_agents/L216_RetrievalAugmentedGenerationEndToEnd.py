"""L216: a whole RAG pipeline with a stand-in model, including the not-found path. Run: ./run.sh 216"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    docs = {"d1": "Returns are accepted within 30 days of delivery.",
            "d2": "Express delivery costs 99 rupees.",
            "d3": "Passwords can be reset from the login page."}
    STOP = {"the", "a", "is", "of", "within", "can", "be", "how", "what", "are", "do", "does", "i", "long", "much"}

    def words(s):
        return {w.strip("?.,").lower().rstrip("s") for w in s.split()} - STOP

    def retrieve(question, minimum=1):
        scored = [(len(words(question) & words(t)), i) for i, t in docs.items()]
        return [i for score, i in sorted(scored, reverse=True) if score >= minimum][:2]

    def fake_model(ids):
        if not ids:
            return {"answer": "I could not find that in the documents.", "cites": []}
        return {"answer": docs[ids[0]], "cites": [ids[0]]}

    def rag(question):
        found = retrieve(question)
        reply = fake_model(found)
        assert all(c in found for c in reply["cites"])
        return reply

    check(rag("How much does express delivery cost?")["cites"] == ["d2"], "right source, cited")
    check("30 days" in rag("How long are returns accepted?")["answer"], "answered from the document")
    check(rag("Do you ship to Mars?")["cites"] == [], "nothing relevant: it says so")
    check(retrieve("And how much is it?") == [], "a bare follow-up retrieves nothing")
    rewritten = "express delivery: and how much is it?"
    check(retrieve(rewritten)[0] == "d2", "rewritten with its topic, it works")
    print("All checks passed.")


if __name__ == "__main__":
    main()
