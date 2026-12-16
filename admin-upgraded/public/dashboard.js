(() => {

    fetch('https://us-central1-greetx-a993b.cloudfunctions.net/api/hellokrushi').then((res) => {
        return res.json()
    })
        .then((data) => {
            document.querySelector('#NoProduct1').classList.add('d-none');
            document.querySelector('#NoProduct2').classList.add('d-none');
            document.querySelector('#NoProduct3').classList.add('d-none');
            document.querySelector('#NoProduct4').classList.add('d-none');
            document.querySelector('#NoProduct5').classList.add('d-none');
            console.log(data);
            document.querySelector('#userCount').innerHTML = data.users;
            document.querySelector('#allPostCount').innerHTML = data.feedposts;
            document.querySelector('#productCount').innerHTML = data.products;
            document.querySelector('#reportedPostCount').innerHTML = data.reported;
            document.querySelector('#shetiCount').innerHTML = data.sheti;
        }).catch((error) => {
            console.log(error.message);
            document.querySelector('#NoProduct1').classList.remove('d-none');
            document.querySelector('#NoProduct2').classList.remove('d-none');
            document.querySelector('#NoProduct3').classList.remove('d-none');
            document.querySelector('#NoProduct4').classList.remove('d-none');
            document.querySelector('#NoProduct5').classList.remove('d-none');
        })

})();
