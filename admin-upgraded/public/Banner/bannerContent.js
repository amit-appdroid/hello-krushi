
var firestore = firebase.firestore();

document.getElementById('NoProduct').style.display = 'flex';


var RenderTableBody = document.getElementById('RenderTableBody');
var paginationindex = 0;
var tempcollection = [];
var originalcollection = [];
var pagestatus = 0;
var lastVisible = null;// Base query
var SerNo = 0;
// Base query
var BannerQuery = firebase.firestore().collection("BannerContent").orderBy("date", "desc");

(() => {
    firebase.firestore().collection("BannerCategory").orderBy('name', 'asc').get().then((querySnapshot) => {
        var BannerCategories = [];
        querySnapshot.forEach((doc) => {

            BannerCategories.push({
                id: doc.id,
                name: doc.data().name
            })
        });
        console.log(BannerCategories)
        return BannerCategories;
    }).then((BannerCategories) => {
        console.log(BannerCategories);
        BannerCategories.forEach((data) => {
            $("#categorySelect").append(`
                <option value="${data.name}" data-id="${data.id}" >${data.name}</option>
            `);

            $("#categorySelectEdit").append(`
                <option value="${data.name}" data-id="${data.id}" >${data.name}</option>
            `);
        });

    })

})();

function getAllBanners() {

    paginationindex = 0;
    tempcollection = [];
    originalcollection = [];
    pagestatus = 0;
    SerNo = 0;
    lastVisible = null;
    $("#RenderCardsDetails").html('');
    BannerQuery.limit(4).get().then((querySnapshot) => {
        lastVisible = querySnapshot.docs[querySnapshot.docs.length - 1];
        querySnapshot.forEach((doc) => {
            tempcollection.push({
                id: doc.id,
                SerNo: ++SerNo,
                ...doc.data()
            });
        });
    }).then(() => {
        originalcollection[pagestatus] = tempcollection;
        renderCardsData(originalcollection, pagestatus);
        if (originalcollection.length <= 0) {
            document.getElementById('UserListTable').style.display = "none";
            document.getElementById('NoProduct').style.display = "flex";
            document.getElementById('next').classList.add('d-none');
        } else {
            document.getElementById('UserListTable').style.display = "block";
            document.getElementById('NoProduct').style.display = "none";
            document.getElementById('next').classList.remove('d-none');
        }
    })
}
getAllBanners();



var NextBt = document.getElementById("next");
function nextPage() {
    tempcollection = [];
    // console.log(pagestatus)

    if (pagestatus === paginationindex) {
        paginationindex++;
        pagestatus++;
        document.getElementById('LoadingMore').innerHTML = '<i class="fas fa-spinner fa-spin "></i>';
        BannerQuery.startAfter(lastVisible).limit(4)
            .get().then((querySnapshot) => {
                querySnap = querySnapshot.size
                if (querySnapshot.size === 0) {
                    NextBt.disabled = true;
                    swal("There is no data is available")
                    document.getElementById('LoadingMore').innerHTML = '<i class="fas fas fa-angle-down"></i>';
                }
                else {

                    lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                    querySnapshot.forEach((doc) => {
                        tempcollection.push({
                            id: doc.id,
                            ...doc.data()
                        });

                    });
                    originalcollection[pagestatus] = tempcollection;
                    document.getElementById('LoadingMore').innerHTML = '<i class="fas fas fa-angle-down"></i>';
                    renderCardsData(originalcollection, pagestatus);
                }
            })
        // console.log(pagestatus)
    }
    else {
        console.log(pagestatus)
    }
}



function renderCardsData(orginalcollection, currentStatus) {
    orginalcollection[currentStatus].forEach((data) => {
        $("#RenderCardsDetails").append(`
            <div class="col-12 col-lg-4 col-xl-3 col-sm-6 col-md-6" id="${data.docid}-remove" >
                <div class="card shadow-none border-0 rounded-0">
                    <div class="card-body text-center p-0 m-0">
                        <img src="${data.image}" class="shadow-sm" alt="" style="width:100%; height: 100%; border-radius : 10px" />
                        <div style="position: absolute; top: 5px; right: 5px;">
                            <button type="button" class="btn btn-sm rounded-5 btn-info border-0 shadow-none" data-toggle="modal" data-target="#editBannerDetails" onclick="clickToEditContent('${data.id}')" > 
                                <i class="fas fa-pen"></i> Edit
                            </button>
                        </div>
                        <h6 class="mb-0 mt-2">${data.bannerCategory}</h6>
                        <p class="">${data.imageName}</p>
                        <div style="position: absolute; top: 40px; right: 5px;">
                            <button type="button" class="btn btn-sm shadow-none rounded-0 btn-danger" id="${data.docid}" onclick="DeleteBanner('${data.docid}')">
                                <i class="fas fa-trash-alt"></i>
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        `);
    })
}


function DeleteBanner(docid) {
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this data",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("BannerContent").doc(docid).delete().then(function () {
            document.getElementById(`${docid}-remove`).remove();
            swal("Successfull", "Document Deleted ", "success")
        }).catch(function (e) {
            console.error("Error removing document: ", e)
        })
    });
}


var KEYWORDS_SPLIT = [];
var searchInputData = [];
function handleToAddBannerContent() {

    var categorySelect = document.getElementById("categorySelect");
    var iamgeName = document.getElementById("iamgeName");
    var iamgeDescription = document.getElementById("iamgeDescription");
    var ImagePreviewAdd = document.getElementById("ImagePreviewAdd");


    if (categorySelect.value !== '' && iamgeName.value !== '' && iamgeDescription.value !== '' && ImagePreviewAdd.src != '' && searchInputData.length !== 0) {

        document.getElementById('handleToAddBannerContent').innerHTML = '<i class="fa-solid fa-spinner fa-spin "></i>';
        document.getElementById('error-cat').classList.add('d-none');
        document.getElementById('error-name').classList.add('d-none');
        document.getElementById('error-desc').classList.add('d-none');
        document.getElementById('error-search').classList.add('d-none');
        document.getElementById('error-image').classList.add('d-none');


        KEYWORDS_SPLIT.push($("#categorySelect").val())
        const containsLetters = word => /[a-zA-Z0-9]/.test(word);

        const keywords = KEYWORDS_SPLIT.flatMap(word => {
            if (containsLetters(word)) {
                return [...Array(word.length)].map((_, i) => word.slice(0, i + 1).toLowerCase());
            } else {
                return [word];
            }
        });
        const keywords_chips = [];
        searchInputData.forEach(word => {
            const wordLowercase = word.toLowerCase(); // Convert word to lowercase
            const wordSubstrings = splitIntoSubstrings(wordLowercase);
            keywords_chips.push(...wordSubstrings);
        });


        firebase.firestore().collection('BannerContent').add({
            bannerCategory: $("#categorySelect").val(),
            categoryId: $('#categorySelect').find(':selected').data('id'),
            image: ImagePreviewAdd.src,
            imageName: iamgeName.value,
            keywords: [...keywords, ...keywords_chips],
            searchChips: searchInputData,
            imageDesc: iamgeDescription.value,
            date: firebase.firestore.Timestamp.fromDate(new Date()).toDate()
        }).then(() => {
            swal('Successfully', 'Data added successfully...', 'success').then(() => {
                categorySelect.value = '';
                iamgeName.value = '';
                iamgeDescription.value = '';
                uploadImageAdd.value = '';
                searchInputData = [];
                ImagePreviewAdd.src = 'https://www.freeiconspng.com/uploads/upload-icon-30.png';
                document.getElementById('chipsSpaceAdd').innerHTML = '';
                document.getElementById('handleToAddBannerContent').innerHTML = 'Add Content';
                $("#addBannerDetails").modal('hide');
                getAllBanners();
            })
        })

    } else {
        document.getElementById('handleToAddBannerContent').innerHTML = 'Add Content';
        if (categorySelect.value === '') {
            document.getElementById('error-cat').classList.remove('d-none');
            document.getElementById('error-cat').innerText = 'Please fill Category';
        } else {
            document.getElementById('error-cat').classList.add('d-none');
        }


        if (iamgeName.value === '') {
            document.getElementById('error-name').classList.remove('d-none');
            document.getElementById('error-name').innerText = 'Please fill Image Name';
        } else {
            document.getElementById('error-name').classList.add('d-none');
        }

        if (iamgeDescription.value === '') {
            document.getElementById('error-desc').classList.remove('d-none');
            document.getElementById('error-desc').innerText = 'Please fill Iamge Description';
        } else {
            document.getElementById('error-desc').classList.add('d-none');
        }

        if (searchInputData.length === 0) {
            document.getElementById('error-search').classList.remove('d-none');
            document.getElementById('error-search').innerText = 'Please Enter some keyword for search..';
        } else {
            document.getElementById('error-search').classList.add('d-none');
        }
        if (ImagePreviewAdd.src === '') {
            document.getElementById('error-image').classList.remove('d-none');
            document.getElementById('error-image').innerText = 'Please upload Image';
        } else {
            document.getElementById('error-image').classList.add('d-none');
        }
    }

}




var BContentID;
function clickToEditContent(id) {
    console.log(id);
    searchInputData = [];
    BContentID = id;
    var categorySelect = document.getElementById("categorySelectEdit");
    var iamgeName = document.getElementById("iamgeNameEdit");
    var iamgeDescription = document.getElementById("iamgeDescriptionEdit");
    var ImagePreviewAddEdit = document.getElementById("ImagePreviewAddEdit");

    firebase.firestore().collection("BannerContent").doc(id).get().then((doc) => {
        categorySelect.value = doc.data().bannerCategory;
        iamgeName.value = doc.data().imageName;
        iamgeDescription.value = doc.data().imageDesc;
        ImagePreviewAddEdit.src = doc.data().image;
        searchInputData = doc.data().searchChips ? doc.data().searchChips : [];
        console.log(searchInputData)
        updateChips($('#chipsSpaceEdit'), searchInputData);


    })
}

function handleToEditBanner() {

    var categorySelect = document.getElementById("categorySelectEdit");
    var iamgeName = document.getElementById("iamgeNameEdit");
    var iamgeDescription = document.getElementById("iamgeDescriptionEdit");
    var ImagePreviewAddEdit = document.getElementById("ImagePreviewAddEdit");


    if (categorySelect.value !== '' && iamgeName.value !== '' && iamgeDescription.value !== '' && ImagePreviewAddEdit.src != '' && searchInputData.length !== 0) {

        document.getElementById('handleToAddBannerContent').innerHTML = '<i class="fa-solid fa-spinner fa-spin "></i>';
        document.getElementById('error-cat').classList.add('d-none');
        document.getElementById('error-name').classList.add('d-none');
        document.getElementById('error-desc').classList.add('d-none');
        document.getElementById('error-search').classList.add('d-none');
        document.getElementById('error-image').classList.add('d-none');


        KEYWORDS_SPLIT.push($("#categorySelectEdit").val())
        const containsLetters = word => /[a-zA-Z0-9]/.test(word);

        const keywords = KEYWORDS_SPLIT.flatMap(word => {
            if (containsLetters(word)) {
                return [...Array(word.length)].map((_, i) => word.slice(0, i + 1).toLowerCase());
            } else {
                return [word];
            }
        });
        const keywords_chips = [];
        searchInputData.forEach(word => {
            const wordLowercase = word.toLowerCase(); // Convert word to lowercase
            const wordSubstrings = splitIntoSubstrings(wordLowercase);
            keywords_chips.push(...wordSubstrings);
        });


        firebase.firestore().collection('BannerContent').doc(BContentID).update({
            bannerCategory: $("#categorySelectEdit").val(),
            categoryId: $('#categorySelectEdit').find(':selected').data('id'),
            image: ImagePreviewAddEdit.src,
            imageName: iamgeName.value,
            keywords: [...keywords, ...keywords_chips],
            searchChips: searchInputData,
            imageDesc: iamgeDescription.value,
        }).then(() => {
            swal('Successfully', 'Data added successfully...', 'success').then(() => {
                categorySelect.value = '';
                iamgeName.value = '';
                iamgeDescription.value = '';
                uploadImageAdd.value = '';
                searchInputData = [];
                ImagePreviewAddEdit.src = 'https://www.freeiconspng.com/uploads/upload-icon-30.png';
                document.getElementById('chipsSpaceAdd').innerHTML = '';
                document.getElementById('handleToAddBannerContent').innerHTML = 'Add Content';
                $("#editBannerDetails").modal('hide');
                getAllBanners();
            })
        })

    } else {
        document.getElementById('handleToAddBannerContent').innerHTML = 'Add Content';
        if (categorySelect.value === '') {
            document.getElementById('error-cat').classList.remove('d-none');
            document.getElementById('error-cat').innerText = 'Please fill Category';
        } else {
            document.getElementById('error-cat').classList.add('d-none');
        }


        if (iamgeName.value === '') {
            document.getElementById('error-name').classList.remove('d-none');
            document.getElementById('error-name').innerText = 'Please fill Image Name';
        } else {
            document.getElementById('error-name').classList.add('d-none');
        }

        if (iamgeDescription.value === '') {
            document.getElementById('error-desc').classList.remove('d-none');
            document.getElementById('error-desc').innerText = 'Please fill Iamge Description';
        } else {
            document.getElementById('error-desc').classList.add('d-none');
        }

        if (searchInputData.length === 0) {
            document.getElementById('error-search').classList.remove('d-none');
            document.getElementById('error-search').innerText = 'Please Enter some keyword for search..';
        } else {
            document.getElementById('error-search').classList.add('d-none');
        }
        if (ImagePreviewAddEdit.src === '') {
            document.getElementById('error-image').classList.remove('d-none');
            document.getElementById('error-image').innerText = 'Please upload Image';
        } else {
            document.getElementById('error-image').classList.add('d-none');
        }
    }



}


function clickToUploadImage(inputField, previewImage, STATUS, buttonId) {
    if (STATUS === 'ADD') {
        console.log(inputField, previewImage, STATUS, buttonId);

        const ref = firebase.storage().ref();
        const fileInput = document.getElementById(inputField);
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(buttonId).innerHTML = '<img src="https://cdn.pixabay.com/animation/2023/03/20/02/45/02-45-27-186_512.gif" style="width:auto; height: 25px;" />';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`BannerImages/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        uplaodedURL = url;
                        console.log(url);
                        document.getElementById(previewImage).src = url
                        document.getElementById(buttonId).innerHTML = 'Uplaod'
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            document.getElementById(buttonId).innerHTML = 'Uplaod'
            // swal("Please upload a file");
        }


    } else if (STATUS === 'UPDATE') {
        console.log(inputField, buttonId, STATUS);

        const ref = firebase.storage().ref();
        const fileInput = document.getElementById(inputField);
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(buttonId).innerHTML = '<img src="https://cdn.pixabay.com/animation/2023/03/20/02/45/02-45-27-186_512.gif" style="width:auto; height: 25px;" />';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`BannerImages/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        uplaodedURL = url;
                        console.log(url);
                        document.getElementById(previewImage).src = url
                        document.getElementById(buttonId).innerHTML = 'Uplaod'
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            document.getElementById(buttonId).innerHTML = 'Uplaod'
            // swal("Please upload a file");
        }
    }
}




function handleToAdd(event) {
    if (event.which === 13 || event.keyCode === 13) {
        var inputVal = $("#searchKeywords").val();
        if (inputVal === '') {
            // nothing
        } else {
            searchInputData.push(inputVal);
            console.log(searchInputData)
            updateChips($("#chipsSpaceAdd"), searchInputData);
            $("#searchKeywords").val('');
        }
    }
}

function handleToUpdate(event) {
    if (event.which === 13 || event.keyCode === 13) {
        var inputVal = $("#searchKeywordsEdit").val();
        if (inputVal === '') {
            // nothing
        } else {
            searchInputData.push(inputVal);
            // console.log(searchInputData)
            updateChips($("#chipsSpaceEdit"), searchInputData);
            $("#searchKeywordsEdit").val('');
        }
    }
}

function clickToAdd(id) {
    if (id === 'enterToAdd') {
        var inputVal = $("#searchKeywords").val();
        if (inputVal === '') {
            // nothing
        } else {
            searchInputData.push(inputVal);
            // console.log(searchInputData)
            updateChips($("#chipsSpaceAdd"), searchInputData);
            $("#searchKeywords").val('');
        }
    } else if (id === 'enterToUpdate') {
        var inputVal = $("#searchKeywordsEdit").val();
        if (inputVal === '') {
            // nothing
        } else {
            searchInputData.push(inputVal);
            // console.log(searchInputData)
            updateChips($("#chipsSpaceEdit"), searchInputData);
            $("#searchKeywordsEdit").val('');
        }
    }
}


function updateChips(chipsContainer, searchInputData) {
    chipsContainer.html('');
    searchInputData.forEach(chipText => {
        var chip = $('<div class="chip">');
        chip.on('click', function () {
            chipClickHandler(chipsContainer, searchInputData, chipText);
        });
        chip.append(
            $('<span class="chip--text">').text(chipText),
            $('<span class="chip--button">').text('x')
        );
        chipsContainer.append(chip);
    });
}

function chipClickHandler(chipsContainer, searchInputData, chipText) {
    var chipIndex = searchInputData.indexOf(chipText);
    if (chipIndex !== -1) {
        searchInputData.splice(chipIndex, 1);
        console.log(searchInputData);
        updateChips(chipsContainer, searchInputData);
    }
}

function splitIntoSubstrings(word) {
    const substrings = [];
    for (let i = 1; i <= word.length; i++) {
        substrings.push(word.slice(0, i));
    }
    return substrings;
}
